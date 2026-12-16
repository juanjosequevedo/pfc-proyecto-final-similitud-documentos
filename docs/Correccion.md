# Informe de corrección — Similitud entre documentos

Si dejamos de comparar dos textos, ¿cómo sabemos que no perdimos una pareja que debía aparecer en la respuesta? Para contestar seguimos una frase desde que separamos las palabras hasta que elegimos los primeros resultados.

Usamos $t$ para la cantidad de palabras, $k\geq 1$ para el tamaño de cada grupo y $n$ para el número de documentos. Las posiciones empiezan en cero.

## 1. Qué palabras entran en la cuenta

### `normalizar`

Al pasar «¡Gato, GATO 2!» a minúsculas y cambiar los signos por espacios obtenemos « gato  gato 2 ». Separar y quitar las entradas vacías deja `Vector("gato", "gato", "2")`. Dos separadores seguidos tienen el mismo efecto que uno. Si solo hay signos, el resultado queda vacío.

Con `isLetterOrDigit` conservamos las letras y los dígitos en el orden en que aparecen. Por ejemplo, al escribir «Niño, canción 2» obtenemos `Vector("niño", "canción", "2")`. La coma separa las palabras y tanto la ñ como la ó se mantienen.

### `fragmentos`

Llamamos $g_i$ al grupo de $k$ palabras que empieza en $i$. Queremos obtener $m=\max(0,t-k+1)$ grupos.

**Al empezar.** Todavía tenemos las $t$ palabras y no hemos guardado ningún grupo. Si $t<k$, la respuesta vacía ya es la esperada.

**Después de $r$ pasos.** Suponemos que guardamos $g_0,\ldots,g_{r-1}$ en ese orden y que quedan las palabras desde la posición $r$. Si hay al menos $k$, `take(k)` recoge exactamente $g_r$. Lo agregamos al final y `tail` quita la primera palabra. Así el siguiente llamado comienza en $r+1$ y lleva los primeros $r+1$ grupos.

**Al terminar.** Cada paso quita una palabra. Cuando $t-r<k$ ya no cabe otro grupo. La primera vez que ocurre, para $t\geq k$, tenemos $r=t-k+1$. Por eso no falta el último fragmento ni se agrega uno incompleto.

### `huella` y `huellas`

Al convertir el resultado en conjunto, cada grupo diferente ocupa un lugar. Para $t\geq k$ se cumple

$$
|H_k(d)|\leq t-k+1.
$$

Si todos son distintos, cada uno aporta un lugar y hay igualdad. Si se repite alguno, por lo menos dos posiciones aportan el mismo elemento y el tamaño disminuye. Esto también muestra por qué la igualdad exige que no haya repeticiones.

Por ejemplo, con «sol sol sol» y $k=2$ obtenemos dos veces «sol sol» y la huella tiene tamaño uno. Para $t<k$ usamos la cota $m$ definida arriba, pues el conjunto está vacío y $t-k+1$ podría ser negativo.

Al aplicar `map` a los documentos, la posición $i$ recibe $H_k(d_i)$. Incluso si dos textos son iguales, cada uno conserva su lugar.

## 2. Cuánto se parecen dos documentos

### `jaccard`

Sean $A$ y $B$ las dos huellas. Al conservar los elementos de $A$ que también pertenecen a $B$, contamos $a=|A\cap B|$. Como cada conjunto ya quitó sus repeticiones, al sumar ambos tamaños solo contamos dos veces los elementos comunes. Restamos una copia de cada uno.

$$
u=|A|+|B|-a=|A\cup B|.
$$

Si $u=0$, ambos están vacíos y devolvemos 0 por definición. En los demás casos dividimos $a$ entre $u$. Como $0\leq a\leq u$, la respuesta queda entre 0 y 1. Para las frases del gato resulta $2/(4+4-2)=1/3$.

### `parejas` y `similitudes`

Para cada $i$ escogemos los valores de $j$ desde $i+1$ hasta $n-1$. Así evitamos comparar un documento consigo mismo o volver a tomar la pareja al revés. Cualquier par con $0\leq i<j<n$ aparece al visitar su primer número y elegir el segundo.

$$
(n-1)+(n-2)+\cdots+1=\frac{n(n-1)}{2}.
$$

Con cero o un documento no hay parejas. Para cada entrada $(i,j)$ de la lista, `similitudes` conserva las dos posiciones y agrega $J(H_i,H_j)$, donde $H_i=H_k(d_i)$. El recorrido con `map` mantiene el orden y la cantidad de respuestas.

## 3. Qué podemos descartar

### `indiceInvertido`

Por cada $g$ de la huella en la posición $i$ escribimos $(g,i)$. Al reunir las entradas por su primer dato, $i$ queda bajo la clave $g$ exactamente cuando el documento contenía ese grupo.

$$
i\in I(g)\iff g\in H_i.
$$

Una huella vacía no aporta entradas. Si todas lo están, el mapa queda vacío.

### `parejasCandidatas`

Para cada clave ordenamos las posiciones y tomamos las combinaciones de dos. Si aparece $(i,j)$, ambos estaban en el mismo conjunto y comparten ese fragmento. En sentido contrario, si comparten $g$, sus posiciones están en $I(g)$ y al formar las combinaciones sale esa pareja. Quitar copias deja una aparición aunque coincidan muchas veces.

**¿Qué pasa si una pareja no aparece?** Si tuviera un grupo en común, la habríamos encontrado al revisar esa clave. Por lo tanto,

$$
(i,j)\notin C\Rightarrow H_i\cap H_j=\varnothing
\Rightarrow J(H_i,H_j)=0,
$$

donde $C$ reúne las candidatas. La última parte vale también cuando ambas huellas están vacías.

## 4. Cuáles quedan de primeras

### `ranking`

Conservamos las mediciones cuyo valor $s$ cumple $s\geq\tau$. Una coincidencia justo en el límite sí entra. Al ordenar por $(-s,i,j)$ queda primero la similitud mayor. En un empate decidimos por la menor posición inicial y luego por la segunda. Si pasan $b$ parejas, `take(p)` entrega las primeras $\min(b,p)$.

### Los dos caminos

Para $\tau>0$ todas las parejas descartadas por el índice quedarían por debajo del límite. A las demás les hacemos la misma cuenta. Con el mismo desempate y el mismo tope, `detectarDirecto` y `detectarConIndice` entregan la misma respuesta.

Con $\tau=0$ también cuentan los ceros. Por eso la versión secuencial con índice vuelve a tomar todas las parejas en ese caso.

## 5. Qué cambia al repartir las cuentas

En `huellasPar` cada documento pertenece a una sola mitad. Poner la izquierda antes de la derecha devuelve el orden inicial. En `indiceInvertidoPar`, si la primera parte tiene $b$ documentos, la posición local $j$ de la segunda corresponde a $b+j$. Para cada grupo, `fusionar` reúne los dos conjuntos mediante la unión. Si falta en un lado, ese lado aporta el conjunto vacío.

En `similitudesPar`, cuando queda a lo sumo una pareja o la cantidad es menor que el corte, usamos la cuenta secuencial. Supongamos que para listas más cortas obtenemos las mismas mediciones en el mismo orden. Al dividir una lista de dos o más entradas, cada lado es más corto. Por la suposición, ambos devuelven la parte que les corresponde. Al juntarlos recuperamos la lista completa. Como el tamaño disminuye, siempre llegamos al caso inicial.

Así, `detectarDirectoPar` y `detectarConIndicePar` conservan el resultado de sus versiones secuenciales. Cuando el umbral es cero, las dos revisan todas las parejas. Por ejemplo, «sol» y «luna» no comparten palabras, pero su similitud de cero alcanza el límite. Con $k=1$ y $p=1$ ambas devuelven `Vector((0, 1, 0.0))`.

## 6. Pruebas del proyecto

Ejecutamos `gradlew.bat test --rerun-tasks` y pasaron las 107 pruebas. De las 90 que escribimos, 60 corresponden a las funciones secuenciales y 30 a las paralelas. Las otras 17 vienen con el proyecto.
