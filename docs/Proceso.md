# Informe de proceso — Similitud entre documentos

¿Cuánto se parecen dos frases que empiezan igual y terminan en lugares distintos? Para seguir las cuentas usamos los tres textos del primer ejemplo del proyecto. Tomamos tres palabras seguidas cada vez, es decir, $k=3$.

| Posición | Texto |
|---:|---|
| 0 | el gato duerme en el sofa |
| 1 | el gato duerme en la alfombra |
| 2 | la lluvia moja el parque |

## 1. De la frase a los fragmentos

Si escribimos `¡El gato duerme, en el sofa!`, `normalizar` pasa las mayúsculas a minúsculas. Con `map` revisamos cada carácter y cambiamos los signos por espacios. Al separar las palabras, `filter` quita las entradas vacías que quedaron al comienzo, entre dos espacios o al final.

### Llamados de `fragmentos`

Para leer la pila llamamos A a «el gato duerme», B a «gato duerme en», C a «duerme en el» y D a «en el sofa». La auxiliar `aux` recibe lo que falta por leer y lo que ya guardamos.

| Paso | Palabras que recibe | Fragmentos guardados al entrar | Qué hace |
|---:|---|---|---|
| 0 | el gato duerme en el sofa | [] | Guarda A y quita «el» |
| 1 | gato duerme en el sofa | [A] | Guarda B y quita «gato» |
| 2 | duerme en el sofa | [A, B] | Guarda C y quita «duerme» |
| 3 | en el sofa | [A, B, C] | Guarda D y quita «en» |
| 4 | el sofa | [A, B, C, D] | Devuelve lo guardado |

¿Por qué quitamos una sola palabra si acabamos de tomar tres? Si quitáramos las tres, el siguiente grupo empezaría en «en» y perderíamos B y C.

### Pila de llamadas

```mermaid
flowchart TD
 F["fragmentos espera el resultado"] --> A["aux con 6 palabras y []"]
 A --> B["aux con 5 palabras y [A]"]
 B --> C["aux con 4 palabras y [A, B]"]
 C --> D["aux con 3 palabras y [A, B, C]"]
 D --> E["aux con 2 palabras y [A, B, C, D]"]
 E --> R["fragmentos devuelve [A, B, C, D]"]
```

Cada flecha entre llamados de `aux` reemplaza los datos del paso anterior. Al regresar ya tenemos la respuesta completa. Por eso la recursión es de cola y basta un espacio en la pila para la auxiliar.

## 2. Qué tienen en común los textos

`huella` convierte los grupos en un conjunto. Si «el gato duerme» apareciera dos veces en el primer documento, contaría una sola vez. Con `huellas` aplicamos esa operación a cada fila mediante `map` y conservamos su posición.

| Posición | Fragmentos de la huella |
|---:|---|
| 0 | A, B, C, D |
| 1 | A, B, «duerme en la», «en la alfombra» |
| 2 | «la lluvia moja», «lluvia moja el», «moja el parque» |

`parejas(3)` toma primero el 0 y lo acompaña con 1 y 2. Al llegar al 1 solo queda el 2. Con `similitudes` usamos `map` para añadir a cada pareja el valor que calcula `jaccard`.

| Pareja | Grupos comunes | Grupos distintos entre ambos | Similitud |
|---|---:|---:|---:|
| (0, 1) | 2 | 6 | $2/6=1/3$ |
| (0, 2) | 0 | 7 | 0 |
| (1, 2) | 0 | 7 | 0 |

## 3. Cómo evitamos dos comparaciones

En `indiceInvertido` anotamos junto a cada grupo la posición de donde salió. Para A tenemos `(A, 0)` y `(A, 1)`. Con `groupBy` reunimos las entradas que tienen la misma primera parte. Así podemos buscar A y encontrar directamente el conjunto `{0, 1}`.

Al consultar B obtenemos los mismos dos números. Los demás grupos apuntan a un solo texto. En `parejasCandidatas`, `flatMap` reúne las parejas de todas las entradas y `distinct` deja una sola copia de `(0, 1)`.

Con un umbral de $0.2$ y un máximo de cinco resultados, `ranking` descarta los dos ceros de la tabla. Por el camino del índice solo llega la primera fila. En ambos casos devolvemos una pareja aunque haya espacio para cinco.

## 4. Los mismos pasos en paralelo

`huellasPar` deja el texto 0 a la izquierda y los textos 1 y 2 a la derecha. Podemos empezar por cualquiera de los dos lados. Al reunirlos ponemos primero la izquierda para conservar las posiciones.

En `indiceInvertidoPar` el segundo lado empieza a contar desde cero. Por ejemplo, A aparece en la posición local 0 de esa mitad. Le sumamos 1 porque hay un documento antes del corte. Al recorrer el mapa derecho con `foldLeft`, `fusionar` toma lo reunido hasta ese momento y agrega las posiciones de cada entrada. Para A junta $\{0\}$ con $\{1\}$.

### Pila de `similitudesPar` con corte 2

Llamamos P, Q y R a las parejas de la tabla, en ese orden. El llamado inicial recibe tres. La derecha recibe dos y vuelve a dividirse porque el programa se detiene cuando hay **menos** parejas que el corte o queda a lo sumo una.

```mermaid
flowchart TD
 A["P, Q, R"] --> B["P"]
 A --> C["Q, R"]
 C --> D["Q"]
 C --> E["R"]
 D --> F["Reunimos Q y R"]
 E --> F
 B --> G["Reunimos P con Q y R"]
 F --> G
```

En la tabla escribimos primero el llamado que espera y al final el que está trabajando. Mostramos un orden posible. Las dos ramas pueden terminar en otro orden.

| Paso | Camino de llamadas | Qué queda pendiente |
|---:|---|---|
| 1 | [P,Q,R] | Reunir la izquierda y la derecha |
| 2 | [P,Q,R] → [P] | Guardamos la respuesta de P con $1/3$ y esperamos la derecha |
| 3 | [P,Q,R] → [Q,R] | Reunir Q con R |
| 4 | [P,Q,R] → [Q,R] → [Q] | Q devuelve 0 y falta R |
| 5 | [P,Q,R] → [Q,R] → [R] | R devuelve 0 |
| 6 | [P,Q,R] → [Q,R] | Entregamos las dos mediciones de la derecha |
| 7 | [P,Q,R] | Ponemos P delante de Q y R |
| 8 | Vacía | El resultado pasa a `ranking` |

A diferencia de `aux`, aquí sí queda una operación al volver de cada división. Hay que juntar dos respuestas. En `detectarDirectoPar` hacemos todo el recorrido de la tabla. En `detectarConIndicePar` solo llega P y resolvemos el cálculo en el primer llamado.
