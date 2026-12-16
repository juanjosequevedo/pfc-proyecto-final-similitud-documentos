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

}
