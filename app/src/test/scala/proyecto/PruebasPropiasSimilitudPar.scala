package proyecto

import org.junit.runner.RunWith
import org.scalatest.funsuite.AnyFunSuite
import org.scalatestplus.junit.JUnitRunner
import proyecto.Similitud._
import proyecto.SimilitudPar._

/**
 * Pruebas de contrato de la versión paralela: cada una compara contra la
 * versión secuencial, que es la condición que pide el enunciado. No se
 * modifican.
 */
@RunWith(classOf[JUnitRunner])
class PruebasPropiasSimilitudPar extends AnyFunSuite {

  // HuellasPar  ----------------------------------------------------------------

  test("huellasPar: Corpus de longitud impar con textos largos y repetitivos") {
    val corpusImpar: Corpus = Vector(
      ("docA", Vector("scala", "usa", "listas", "inmutables", "y", "funciones", "puras", "para", "evitar", "efectos")),
      ("docB", Vector("las", "funciones", "puras", "no", "mutan", "estado", "ni", "generan", "carreras")),
      ("docC", Vector("scala", "usa", "listas", "inmutables", "en", "todo", "el", "curso", "funcional")),
      ("docD", Vector("el", "paralelismo", "reparte", "datos", "entre", "varios", "nucleos", "sin", "cerrojos")),
      ("docE", Vector("un", "corpus", "impar", "parte", "dos", "documentos", "a", "la", "izquierda", "y", "tres", "a", "la", "derecha"))
    )
    assert(huellasPar(corpusImpar, 4) == huellas(corpusImpar, 4))
  }

  test("huellasPar: Corpus con documentos más cortos que k y documentos vacíos") {
    val corpusCortos: Corpus = Vector(
      ("vacio1", Vector.empty[String]),
      ("corto2", Vector("solo", "dos")),
      ("justo3", Vector("exactamente", "tres", "palabras")),
      ("largo4", Vector("este", "documento", "tiene", "cinco", "palabras")),
      ("corto5", Vector("uno")),
      ("vacio6", Vector.empty[String])
    )
    assert(huellasPar(corpusCortos, 3) == huellas(corpusCortos, 3))
  }

  test("huellasPar: Documentos con fragmentos duplicados internos y k = 1") {
    val corpusRep: Corpus = Vector(
      ("r0", Vector("sol", "luna", "sol", "luna", "estrella", "sol")),
      ("r1", Vector("mar", "rio", "lago", "mar", "rio", "oceano")),
      ("r2", Vector("nube", "nube", "nube", "nube")),
      ("r3", Vector("tierra", "fuego", "aire", "agua", "tierra", "aire"))
    )
    assert(huellasPar(corpusRep, 1) == huellas(corpusRep, 1))
  }

  test("huellasPar: Corpus generado con copias parciales (corpusConCopias)") {
    val corpusSintetico: Corpus = corpusConCopias(8, 25, 12, 4, 0.6)
    assert(huellasPar(corpusSintetico, 5) == huellas(corpusSintetico, 5))
  }

  test("huellasPar: Corpus de un solo documento (mitad izquierda vacía en splitAt)") {
    val corpusUnico: Corpus = Vector(
      ("unico", Vector("evaluacion", "perezosa", "permite", "definir", "flujos", "infinitos", "en", "scala"))
    )
    assert(huellasPar(corpusUnico, 3) == huellas(corpusUnico, 3))
  }

  // SimilitudesPar ----------------------------------------------------------------

  test("similitudesPar: Similitudes variadas (0.0, parciales e idénticas) con corte = 2") {
    val docs: Corpus = Vector(
      ("m0", Vector("arbol", "binario", "balanceado", "en", "memoria", "funcional")),
      ("m1", Vector("arbol", "binario", "balanceado", "en", "memoria", "funcional")),
      ("m2", Vector("arbol", "binario", "simple", "sin", "balanceo", "previo")),
      ("m3", Vector("grafo", "dirigido", "aciclico", "con", "pesos", "positivos")),
      ("m4", Vector("arbol", "binario", "balanceado", "con", "pesos", "positivos"))
    )
    val hs = huellas(docs, 2)
    val ps = parejas(docs.length)
    assert(similitudesPar(hs, ps, 2) == similitudes(hs, ps))
  }

  test("similitudesPar: Subconjunto filtrado de parejas candidatas con corte = 1") {
    val docs: Corpus = Vector(
      ("p0", Vector("rojo", "verde", "azul", "amarillo", "blanco", "negro")),
      ("p1", Vector("verde", "azul", "amarillo", "violeta", "gris", "plata")),
      ("p2", Vector("cian", "magenta", "amarillo", "blanco", "negro", "oro")),
      ("p3", Vector("rojo", "verde", "azul", "naranja", "morado", "cafe")),
      ("p4", Vector("blanco", "negro", "gris", "plata", "bronce", "cobre")),
      ("p5", Vector("verde", "azul", "amarillo", "blanco", "negro", "rojo"))
    )
    val hs = huellas(docs, 3)
    val psCandidatas = parejasCandidatas(indiceInvertido(hs))
    assert(similitudesPar(hs, psCandidatas, 1) == similitudes(hs, psCandidatas))
  }

  test("similitudesPar: Vector de parejas vacío con distintos valores de corte") {
    val docs: Corpus = Vector(
      ("v0", Vector("uno", "dos", "tres", "cuatro")),
      ("v1", Vector("cinco", "seis", "siete", "ocho"))
    )
    val hs = huellas(docs, 2)
    val psVacio: Vector[Pareja] = Vector.empty[Pareja]
    assert(similitudesPar(hs, psVacio, 1) == Vector.empty[Medicion])
    assert(similitudesPar(hs, psVacio, 10) == Vector.empty[Medicion])
  }

  test("similitudesPar: Corpus grande con múltiples niveles de división recursiva (corte = 4)") {
    val docs: Corpus = corpusConCopias(10, 30, 15, 5, 0.5)
    val hs = huellas(docs, 4)
    val ps = parejas(docs.length)
    assert(similitudesPar(hs, ps, 4) == similitudes(hs, ps))
  }

  test("similitudesPar: Documentos con huellas vacías (J(vacío, vacío) = 0.0) con corte = 3") {
    val docs: Corpus = Vector(
      ("h0", Vector("corto")),
      ("h1", Vector.empty[String]),
      ("h2", Vector("dos", "palabras")),
      ("h3", Vector("esta", "tiene", "cuatro", "palabras"))
    )
    val hs = huellas(docs, 4)
    val ps = parejas(docs.length)
    assert(similitudesPar(hs, ps, 3) == similitudes(hs, ps))
  }

  // Fusionar --------------------------------------------------------------------

  test("fusionar: Múltiples fragmentos compartidos y disjuntos simultáneamente") {
    val f1: Fragmento = Vector("programacion", "funcional", "pura")
    val f2: Fragmento = Vector("evaluacion", "por", "nombre")
    val f3: Fragmento = Vector("recursion", "de", "cola")
    val f4: Fragmento = Vector("colecciones", "inmutables", "scala")

    val idxA: Indice = Map(f1 -> Set(0, 2), f2 -> Set(1), f3 -> Set(0, 1, 2))
    val idxB: Indice = Map(f1 -> Set(3, 5), f3 -> Set(4), f4 -> Set(3, 4, 5))

    val esperado: Indice = Map(
      f1 -> Set(0, 2, 3, 5),
      f2 -> Set(1),
      f3 -> Set(0, 1, 2, 4),
      f4 -> Set(3, 4, 5)
    )
    assert(fusionar(idxA, idxB) == esperado)
  }

  test("fusionar: Ambos índices completamente disjuntos (sin claves en común)") {
    val k1: Fragmento = Vector("norte", "sur")
    val k2: Fragmento = Vector("este", "oeste")
    val k3: Fragmento = Vector("arriba", "abajo")
    val k4: Fragmento = Vector("dentro", "fuera")

    val idxIzq: Indice = Map(k1 -> Set(0, 1), k2 -> Set(2))
    val idxDer: Indice = Map(k3 -> Set(3, 4), k4 -> Set(5))

    val esperado: Indice = Map(
      k1 -> Set(0, 1),
      k2 -> Set(2),
      k3 -> Set(3, 4),
      k4 -> Set(5)
    )
    assert(fusionar(idxIzq, idxDer) == esperado)
  }

  test("fusionar: Propiedad conmutativa y asociativa de la fusión de índices") {
    val p1: Fragmento = Vector("alfa", "beta", "gamma")
    val p2: Fragmento = Vector("delta", "epsilon", "zeta")

    val m1: Indice = Map(p1 -> Set(0, 1))
    val m2: Indice = Map(p1 -> Set(2), p2 -> Set(3))
    val m3: Indice = Map(p1 -> Set(1, 4), p2 -> Set(3, 5))

    assert(fusionar(m1, m2) == fusionar(m2, m1))
    assert(fusionar(fusionar(m1, m2), m3) == fusionar(m1, fusionar(m2, m3)))
  }

  test("fusionar: Identidad izquierda y derecha con índice vacío y dos vacíos") {
    val q1: Fragmento = Vector("hilo", "principal", "jvm")
    val idxNoVacio: Indice = Map(q1 -> Set(7, 8, 9))
    val idxVacio: Indice = Map.empty[Fragmento, Set[Int]]

    assert(fusionar(idxVacio, idxNoVacio) == idxNoVacio)
    assert(fusionar(idxNoVacio, idxVacio) == idxNoVacio)
    assert(fusionar(idxVacio, idxVacio) == idxVacio)
  }

  test("fusionar: Conjuntos de documentos solapados (idempotencia de unión)") {
    val s1: Fragmento = Vector("ley", "de", "amdahl")
    val s2: Fragmento = Vector("trabajo", "y", "profundidad")

    val primero: Indice = Map(s1 -> Set(10, 11, 12), s2 -> Set(10, 13))
    val segundo: Indice = Map(s1 -> Set(11, 12, 14), s2 -> Set(10, 13))

    val esperado: Indice = Map(
      s1 -> Set(10, 11, 12, 14),
      s2 -> Set(10, 13)
    )
    assert(fusionar(primero, segundo) == esperado)
  }

  // IndiceInvertidoPar -------------------------------------------------------------------

  test("indiceInvertidoPar: vector vacío da índice vacío") {
    assert(indiceInvertidoPar(Vector.empty).isEmpty)
  }

  test("indiceInvertidoPar: una sola huella queda en la posición cero") {
    val hs: Vector[Huella] = Vector(Set(Vector("sol"), Vector("luna")))

    assert(indiceInvertidoPar(hs) == Map(
      Vector("sol") -> Set(0),
      Vector("luna") -> Set(0)
    ))
  }

  test("indiceInvertidoPar: une las posiciones de un fragmento compartido") {
    val hs: Vector[Huella] = Vector(
      Set(Vector("mar"), Vector("arena")),
      Set(Vector("mar"), Vector("ola"))
    )

    assert(indiceInvertidoPar(hs) == Map(
      Vector("mar") -> Set(0, 1),
      Vector("arena") -> Set(0),
      Vector("ola") -> Set(1)
    ))
  }

  test("indiceInvertidoPar: desplaza las posiciones cuando hay tres huellas") {
    val hs: Vector[Huella] = Vector(
      Set(Vector("rojo")),
      Set(Vector("verde")),
      Set(Vector("azul"))
    )

    assert(indiceInvertidoPar(hs) == Map(
      Vector("rojo") -> Set(0),
      Vector("verde") -> Set(1),
      Vector("azul") -> Set(2)
    ))
  }

  test("indiceInvertidoPar: conserva las posiciones de las huellas tras una vacía") {
    val hs: Vector[Huella] = Vector(
      Set.empty,
      Set(Vector("cafe")),
      Set.empty,
      Set(Vector("cafe"), Vector("leche"))
    )

    assert(indiceInvertidoPar(hs) == Map(
      Vector("cafe") -> Set(1, 3),
      Vector("leche") -> Set(3)
    ))
  }

  // DetectarDirectoPar -------------------------------------------------------------------


  test("detectarDirectoPar: corpus vacío da ranking vacío") {
    assert(detectarDirectoPar(Vector.empty, 2, 0.0, 5, 1).isEmpty)
  }

  test("detectarDirectoPar: incluye una similitud igual al umbral") {
    val c: Corpus = Vector(
      ("d0", Vector("cielo", "azul")),
      ("d1", Vector("cielo", "azul", "claro")),
      ("d2", Vector("mar", "tranquilo"))
    )

    assert(detectarDirectoPar(c, 2, 0.5, 5, 1) == Vector((0, 1, 0.5)))
  }

  test("detectarDirectoPar: ordena el ranking y respeta el tope p") {
    val c: Corpus = Vector(
      ("d0", Vector("sol", "luna", "rio")),
      ("d1", Vector("sol", "luna", "mar")),
      ("d2", Vector("sol", "luna", "mar"))
    )

    val esperado: Vector[Medicion] = Vector((1, 2, 1.0), (0, 1, 1.0 / 3.0))

    assert(detectarDirectoPar(c, 2, 0.3, 2, 1) == esperado)
  }

  test("detectarDirectoPar: con umbral cero incluye parejas sin coincidencias") {
    val c: Corpus = Vector(
      ("d0", Vector("pan", "integral")),
      ("d1", Vector("pan", "integral")),
      ("d2", Vector("leche", "fria"))
    )

    val esperado: Vector[Medicion] = Vector((0, 1, 1.0), (0, 2, 0.0), (1, 2, 0.0))

    assert(detectarDirectoPar(c, 2, 0.0, 5, 2) == esperado)
  }

  test("detectarDirectoPar: con dos cortes distintos coincide con la versión secuencial") {
    val c: Corpus = Vector(
      ("d0", Vector("gato", "negro", "duerme")),
      ("d1", Vector("gato", "negro", "corre")),
      ("d2", Vector("perro", "blanco", "corre")),
      ("d3", Vector("perro", "blanco", "duerme"))
    )

    val esperado = detectarDirecto(c, 2, 0.2, 5)

    assert(detectarDirectoPar(c, 2, 0.2, 5, 1) == esperado)
    assert(detectarDirectoPar(c, 2, 0.2, 5, 100) == esperado)
  }

  // DetectarConIndicePar -------------------------------------------------------------------

  test("detectarConIndicePar: corpus vacío y documentos más cortos que k dan ranking vacío"){
    val vacio: Corpus = Vector.empty
    val cortos: Corpus = Vector(
      ("a0", Vector("hola", "mundo")),
      ("a1", Vector("hola", "mundo"))
    )

    assert(detectarConIndicePar(vacio, 3, 0.1, 5, 1).isEmpty)
    assert(detectarConIndicePar(cortos, 3, 0.1, 5, 2) == detectarConIndice(cortos, 3, 0.1, 5))

  }

  test("detectarConIndicePar: incluye similitudes iguales al umbral y descarta las menores"){
    val c: Corpus = Vector(
      ("d0", Vector("cielo", "azul")),
      ("d1", Vector("cielo", "azul", "claro")),
      ("d2", Vector("mar", "tranquilo"))
    )

    assert(detectarConIndicePar(c, 2, 0.5, 5, 1) == Vector((0, 1, 0.5)))
    assert(detectarConIndicePar(c, 2, 0.6, 5, 1).isEmpty)
  }

  test("detectarConIndicePar: ordena el ranking de mayor a menor y respeta el tope p"){
    val c: Corpus = Vector(
      ("d0", Vector("sol", "luna", "rio")),
      ("d1", Vector("sol", "luna", "mar")),
      ("d2", Vector("sol", "luna", "mar"))
    )

    val esperado: Vector[Medicion] = Vector((1, 2, 1.0), (0, 1, 1.0 / 3.0))

    assert(detectarConIndicePar(c, 2, 0.3, 2, 1) == esperado)
    assert(detectarConIndicePar(c, 2, 0.3, 1, 1) == Vector((1, 2, 1.0)))
  }

  test("detectarConIndicePar: coincide con detectarConIndice y detectarDirecto con distintos cortes"){
    val c: Corpus = Vector(
      ("d0", Vector("el", "gato", "duerme", "en","el", "sofa")),
      ("d1", Vector("el", "gato", "duerme", "en","la", "alfombra")),
      ("d2", Vector("la", "lluvia", "moja", "el", "parque")),
      ("d3", Vector("el", "gato", "duerme", "en", "el", "sofa"))
    )

    val esperado = detectarConIndice(c, 3, 0.2, 5)

    assert(detectarConIndicePar(c, 3, 0.2, 5, 1) == esperado)
    assert(detectarConIndicePar(c, 3, 0.2, 5, 100) == esperado)
    assert(detectarConIndicePar(c, 3, 0.2, 5, 2) == detectarDirecto(c, 3, 0.2, 5))
  }

  test("detectarConIndicePar: corpus con copias parciales conocidas (corpusConCopias)"){
    val cCopias: Corpus = corpusConCopias(12, 30, 15, 3, 0.8)
    val esperado = detectarConIndice(cCopias, 3, 0.4, 5)

    assert(detectarConIndicePar(cCopias, 3, 0.4, 5, 2) == esperado)
    assert(detectarConIndicePar(cCopias, 3, 0.4, 5, 16) == esperado)
  }
}
