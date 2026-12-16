# Informe de paralelización — Similitud entre documentos

Con 400 documentos podemos formar 79 800 parejas. Al revisar los fragmentos compartidos quedaron 6 978. Si ya nos ahorramos más de 72 000 comparaciones, ¿cuánto tiempo podemos ganar al repartir las que quedan?

## 1. Cómo dividimos el trabajo

Para calcular la huella del último texto podemos empezar aunque todavía estemos leyendo el primero. Algo parecido ocurre al comparar parejas. Una vez listas las huellas, calcular la similitud entre 0 y 1 no cambia lo que vamos a encontrar entre 0 y 2.

| Función | Qué hace cada lado | Cómo reunimos las respuestas |
|---|---|---|
| `huellasPar` | Calcula las huellas de media colección | Ponemos las de la izquierda antes de las de la derecha |
| `similitudesPar` | Compara un tramo de parejas y lo vuelve a dividir si alcanza el corte y tiene más de una entrada | Juntamos las mediciones en el orden de entrada |
| `indiceInvertidoPar` | Anota dónde aparece cada fragmento en su mitad | Corregimos las posiciones de la derecha y unimos los conjuntos de cada clave |

Aplicar la misma cuenta a distintos datos nos permite repartirlos. Con `parallel` del paquete `common` encargamos cada mitad a una tarea. Solo al comparar parejas volvemos a dividir los tramos. Por eso, aunque tengamos 16 núcleos, en la construcción del índice solo hay dos mitades que puedan avanzar a la vez.

`detectarDirectoPar` usa las dos primeras funciones. `detectarConIndicePar` también construye el índice. En este último camino esperamos a tener el mapa completo antes de sacar las candidatas. Si un fragmento aparece una vez a cada lado, revisar las mitades por separado perdería esa pareja. Al final ordenamos todas las mediciones que pasan el límite para elegir las primeras.

## 2. Cómo tomamos los tiempos

Usamos un Intel Core i7-14650HX con 16 núcleos físicos y 24 hilos. Generamos los textos con `corpusAlAzar`, con semilla inicial 42. Para cada fila usamos la misma entrada en las cuatro soluciones y comprobamos que devolvieran el mismo resultado. Elegimos un umbral de $0.05$ y un máximo de 20 parejas.

Antes de registrar las tablas hicimos tres recorridos con 50 documentos. Medimos el tiempo transcurrido con `System.nanoTime` y lo pasamos a milisegundos. Alternamos el orden de las funciones y tomamos el valor central de cinco mediciones, salvo para 400 documentos, donde hicimos tres. La generación de los textos quedó fuera de la cuenta.

### Cuántas parejas pasan el filtro

Con 100 documentos de 500 palabras hay 4 950 parejas. Cambiamos la cantidad de palabras disponibles $v$ y el tamaño de cada fragmento $k$.

| $v$ | $k$ | Candidatas | Porcentaje del total |
|---:|---:|---:|---:|
| 20 | 3 | 4 950 | 100.00 % |
| 40 | 3 | 4 838 | 97.74 % |
| 40 | 4 | 448 | 9.05 % |
| 30 | 4 | 1 238 | 25.01 % |
| 60 | 4 | 96 | 1.94 % |

Con 40 palabras disponibles, pedir una más por grupo bajó la cantidad de candidatas de 4 838 a 448. También se hizo más difícil encontrar coincidencias al ampliar el vocabulario de 30 a 60. Elegimos $v=40$ y $k=4$ para las siguientes tablas porque queda una parte apreciable de las parejas y podemos observar cuánto cuesta descartarlas.

## 3. Cuánto tarda cada parte

Usamos 500 palabras por documento y corte 128. En cada columna aparecen los tiempos en milisegundos. Para medir las comparaciones ya teníamos listas las huellas y todas las parejas. Para construir el índice partimos de esas mismas huellas.

| Documentos | Huellas | Huellas en paralelo | Comparaciones | Comparaciones en paralelo | Índice | Índice en paralelo |
|---:|---:|---:|---:|---:|---:|---:|
| 50 | 5.46 | 3.13 | 18.33 | 5.12 | 19.03 | 19.37 |
| 100 | 12.43 | 9.93 | 80.90 | 15.06 | 57.77 | 48.10 |
| 200 | 24.11 | 14.45 | 351.59 | 52.29 | 117.31 | 118.91 |
| 400 | 51.29 | 29.89 | 1 362.44 | 205.12 | 258.61 | 273.06 |

Al pasar de 200 a 400 documentos, las parejas subieron de 19 900 a 79 800. Se entiende así por qué la columna de comparaciones casi se cuadruplica. En cambio, para sacar las huellas solo tuvimos que leer el doble de textos.

### Qué corte nos convino

Con 200 documentos medimos `similitudesPar` sobre las mismas 19 900 parejas. Cada corte es cuatro veces el anterior.

| Corte | Tiempo en ms |
|---:|---:|
| 8 | 54.108 |
| 32 | 54.838 |
| 128 | 52.290 |
| 512 | 58.996 |
| 2 048 | 68.210 |

El menor tiempo fue el de **128**. Con 2 048 quedan 16 tramos de unas 1 244 parejas. Si un núcleo termina antes, quedan pocos tramos que pueda tomar. Con 128 llegamos a 256 partes. Bajar hasta 8 produce 4 096 y obliga a reunir muchas más respuestas. La diferencia entre 8 y 128 fue de apenas 1.818 ms. Harían falta más corridas para saber si se mantiene.

## 4. Las soluciones completas

Medimos cada recorrido desde que recibe los textos hasta que entrega el resultado ordenado. Por eso los tiempos pueden diferir de la suma de las etapas medidas por separado. Para calcular el porcentaje de tiempo ahorrado usamos

$$
100\left(1-\frac{T_{\mathrm{par}}}{T_{\mathrm{sec}}}\right).
$$

### Comparar todas las parejas

| Documentos | Secuencial (ms) | Paralela (ms) | Ahorro |
|---:|---:|---:|---:|
| 50 | 28.493 | 9.940 | 65.11 % |
| 100 | 103.479 | 23.936 | 76.87 % |
| 200 | 411.648 | 75.372 | 81.69 % |
| 400 | 1 693.649 | 258.507 | 84.74 % |

### Cuándo conviene construir el índice

| Documentos | Parejas totales | Candidatas | Directo (ms) | Con índice (ms) |
|---:|---:|---:|---:|---:|
| 50 | 1 225 | 125 | 28.493 | 39.655 |
| 100 | 4 950 | 448 | 103.479 | 103.835 |
| 200 | 19 900 | 1 770 | 411.648 | 230.620 |
| 400 | 79 800 | 6 978 | 1 693.649 | 572.568 |

Con 50 documentos gastamos 19.03 ms armando el índice. Comparar todas las parejas tomó 18.33 ms. Ya habíamos gastado más tiempo antes de calcular la primera similitud. Con 100 la diferencia entre las soluciones completas fue de solo 0.356 ms. A partir de 200 observamos una ventaja clara al descartar parejas.

### Qué ganamos al repartir la solución con índice

| Documentos | Secuencial (ms) | Paralela (ms) | Ahorro |
|---:|---:|---:|---:|
| 50 | 39.655 | 31.596 | 20.32 % |
| 100 | 103.835 | 86.741 | 16.46 % |
| 200 | 230.620 | 192.961 | 16.33 % |
| 400 | 572.568 | 374.916 | 34.52 % |

### Qué pasó con textos más cortos y más largos

En la primera fila usamos $v=30$ para mantener suficientes candidatas. En la segunda conservamos $v=40$. Ambas tienen $k=4$ y corte 128.

| Documentos | Palabras | Candidatas | Directo (ms) | Directo paralelo (ms) | Índice (ms) | Índice paralelo (ms) |
|---:|---:|---:|---:|---:|---:|---:|
| 50 | 300 | 124 de 1 225 | 16.059 | 6.331 | 20.282 | 19.576 |
| 100 | 1 000 | 1 553 de 4 950 | 254.037 | 53.386 | 251.913 | 183.827 |

Con 50 textos cortos apenas ahorramos 0.706 ms al repartir la solución con índice. En ninguna fila completa tardamos más al trabajar en paralelo. Donde sí nos costó tiempo fue al construir el mapa de 400 documentos. Dividirlo y volverlo a unir tomó 14.45 ms más que hacerlo de una vez.

Para comparar el largo de los textos podemos mirar las dos pruebas de 100 documentos con el mismo vocabulario. Al pasar de 500 a 1 000 palabras subimos de 448 a 1 553 candidatas. Cada frase tiene más lugares donde puede coincidir con otra.

## 5. ¿Se juntan las dos ganancias?

Con 400 textos, cambiar el método directo por el índice dio $1693.649/572.568\approx2.96$ veces la velocidad inicial. Repartir todas las comparaciones dio $1693.649/258.507\approx6.55$. En esta máquina ganamos más con el segundo cambio.

Al repartir la solución con índice pasamos de 572.568 a 374.916 ms. Sí hubo una ganancia adicional, pero quedó lejos de las 6.55 veces anteriores. Para entenderlo medimos por separado cuánto tardamos en sacar las candidatas del mapa ya construido y cuánto en compararlas.

| Documentos | Sacar candidatas (ms) | Compararlas en secuencia (ms) |
|---:|---:|---:|
| 50 | 3.299 | 2.346 |
| 100 | 5.432 | 10.109 |
| 200 | 14.228 | 41.765 |
| 400 | 47.736 | 156.890 |

Con 400 documentos, comparar las candidatas tomó 156.890 ms. Solo construir el mapa en paralelo ya llevaba 273.056 ms. Ahora la mayor parte del tiempo se va en preparar el índice. Después de calcular las dos mitades todavía hay que corregir las posiciones y recorrer el mapa derecho para unirlo al izquierdo. Además, sacar las parejas sin repetir sigue siendo un paso secuencial.

### Límite según la ley de Amdahl

Llamamos $S$ al tiempo secuencial dividido por el paralelo. Usamos los 16 núcleos físicos y llamamos $f$ a la parte del tiempo que se comporta como trabajo que no conseguimos repartir.

$$
\frac{1}{S}=f+\frac{1-f}{16}
\qquad
f=\frac{1/S-1/16}{1-1/16}.
$$

Si aumentamos la cantidad de núcleos, la parte repartida se acerca a cero. El límite de la aceleración es entonces $1/f$.

| Solución con 400 documentos | Aceleración medida | Parte estimada $f$ | Límite estimado |
|---|---:|---:|---:|
| Directa | 6.55 | 9.61 % | 10.40 |
| Con índice | 1.53 | 63.18 % | 1.58 |

Para el índice, aun con más núcleos, la estimación pasa de 1.53 a solo 1.58. Antes de buscar más núcleos convendría revisar cómo reunimos los mapas. Estos límites salen de los tiempos observados e incluyen esperas y trabajo adicional al dividir. Pueden cambiar con el tamaño de la entrada y con la forma de repartirla.
