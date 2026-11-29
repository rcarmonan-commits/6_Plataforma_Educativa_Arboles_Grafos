# Plataforma Educativa: árboles y grafos

[![CI](https://github.com/rcarmonan-commits/6_Plataforma_Educativa_Arboles_Grafos/actions/workflows/ci.yml/badge.svg)](https://github.com/rcarmonan-commits/6_Plataforma_Educativa_Arboles_Grafos/actions/workflows/ci.yml)

**Estructuras de Datos, Unidad 4 (examen final).** Universidad de Cartagena, Ingeniería de Software.
**Caso 6: Plataforma Educativa.** Estudiante: Rosary Elyn Carmona Navarro.

Una sola aplicación Java de consola que administra la **estructura académica** de una facultad
(facultad → programas → semestres → asignaturas → unidades) con un **árbol general**, y los
**prerrequisitos entre asignaturas** con un **grafo dirigido** implementado con lista de adyacencia.
La asignatura es el punto de unión: es un nodo del árbol y, a la vez, un vértice del grafo.
Es **el mismo objeto** en las dos estructuras.

**Informe completo (PDF):** [docs/informe/Informe_ED_U4_Plataforma_Educativa.pdf](docs/informe/Informe_ED_U4_Plataforma_Educativa.pdf)

---

## 1. Por qué un árbol y por qué un grafo

| Parte del problema | Estructura | Razón |
|---|---|---|
| Facultad, programas, semestres, asignaturas y unidades | **Árbol general** (n-ario) | Cada elemento pertenece a **un solo** padre (una asignatura está en un único semestre) y un padre tiene **cualquier cantidad** de hijos (un semestre tiene 4 o 5 asignaturas). Un árbol binario limitaría a dos hijos; un BST impondría un orden que la jerarquía no tiene. |
| Prerrequisitos entre asignaturas | **Grafo dirigido, no ponderado** | Una asignatura puede tener **varios** prerrequisitos (Estructuras de Datos exige POO y Matemáticas Discretas) y habilitar varias. Eso rompe la regla de "un solo padre", así que no cabe en un árbol. Es **dirigido** porque "POO es prerrequisito de Estructuras" no es reversible. **No lleva pesos** porque un prerrequisito se cumple o no: no hay distancia ni costo que comparar. |

## 2. Diseño del árbol

- **Nodo** ([TreeNode.java](src/main/java/co/edu/unicartagena/plataforma/tree/TreeNode.java)):
  dato + `List<TreeNode<T>> children` + referencia `parent`.
- **Raíz:** `FING`, la Facultad de Ingeniería (nivel 0).
- **Relación padre → hijo:** "contiene". La facultad contiene programas, el programa contiene semestres, etc.
  [NivelAcademico](src/main/java/co/edu/unicartagena/plataforma/model/NivelAcademico.java) impide saltarse niveles.
- **Insertar:** se busca el padre por código y el nodo nuevo se enlaza al final de sus hijos.
- **Buscar:** recorrido en profundidad por código, O(n).
- **Modificar:** cambia nombre y dato propio del tipo; el **código** (identidad) no cambia, así que no se rompe ninguna relación.
- **Eliminar (política en cascada):** se elimina el elemento **con todo su subárbol**, después de mostrarlo y pedir
  confirmación. Cada asignatura eliminada **sale también del grafo** con sus prerrequisitos de entrada y salida.
  La facultad (raíz) no se puede eliminar. Se eligió la cascada porque un semestre sin programa o una unidad sin
  asignatura no tienen sentido académico.
- **Mover:** cambia de padre un subárbol (p. ej. una asignatura a otro semestre); rechaza moverlo dentro de sí mismo.
- **Nivel:** aristas desde la raíz, contando al subir por `parent`. **Altura:** aristas del camino más largo hasta una hoja (hoja = 0).
- **Recorridos:** preorden y postorden (profundidad, recursivos) y por niveles (anchura, con `Queue`).
- **Dibujo:** [TreePrinter](src/main/java/co/edu/unicartagena/plataforma/tree/TreePrinter.java) con `├──`, `└──` y `│`.

Árbol real de la aplicación: **40 nodos, 5 niveles, altura 4, 28 hojas**. La imagen la genera la propia
aplicación (opción 25 del menú, clase `DibujoSvg`) y conserva el orden de los hijos, el mismo que se ve en la
opción 2 y en el recorrido en preorden.

![Árbol de la estructura académica](docs/img/arbol.png)

## 3. Diseño del grafo

- **Vértice:** una asignatura (la misma instancia que está en el árbol).
- **Arista `A → B`:** "A es prerrequisito de B" (hay que aprobar A antes de cursar B).
- **Almacenamiento:** `Map<T, List<T>>` en [Graph.java](src/main/java/co/edu/unicartagena/plataforma/graph/Graph.java),
  con `LinkedHashMap` y `ArrayList` para que el orden sea el de registro y los recorridos sean reproducibles.
- **Grado de salida:** tamaño de la lista del vértice (cuántas asignaturas habilita).
  **Grado de entrada:** en cuántas listas aparece (cuántos prerrequisitos exige).
- **Eliminar un vértice:** se quita su lista (aristas de salida) **y** se borra de las listas de los demás (aristas de entrada).
- **BFS:** cola FIFO; avanza por niveles de distancia y marca al encolar.
- **DFS:** recursivo; baja por el primer vecino no visitado hasta agotar la rama y luego regresa.
- **Problemas resueltos:**
  - **detección de ciclos** (DFS de tres colores): un prerrequisito circular se **rechaza** mostrando el ciclo;
  - **orden de estudio sugerido** (orden topológico de Kahn);
  - **cadena de prerrequisitos más corta** entre dos asignaturas (BFS con reconstrucción del camino);
  - **prerrequisitos acumulados** de una asignatura (BFS sobre las aristas al revés);
  - **grupos independientes** (componentes conexos ignorando la dirección).
- **Integración con el árbol:** al registrar un prerrequisito se consulta el árbol para advertir si el prerrequisito
  está en un semestre igual o posterior, o en otro programa.

Grafo real de la aplicación: **23 vértices y 22 aristas**. Cada flecha va del prerrequisito a la asignatura que
lo exige. Las asignaturas están en la columna de su semestre y en la banda de su programa, tal como aparecen en el
árbol; la caja punteada es la asignatura aislada.

![Grafo de prerrequisitos](docs/img/grafo.png)

Lo que estos datos permiten demostrar:

| Situación | Dónde |
|---|---|
| Vértices con varias conexiones | `POO` (sale a 3), `MDI` (sale a 3), `IS1` (entran 3) |
| Rutas alternativas | `MDI → AAL` directo o `MDI → EDD → AAL`; `POO → IS1` directo o `POO → BD1 → IS1` |
| Camino de más de dos conexiones | `IPR → POO → EDD → AAL` (3 aristas) |
| Conexión inexistente | `IPR → EDD` no existe (solo indirecta); `IPR` y `TOP` no tienen camino |
| BFS ≠ DFS desde el mismo origen | Desde `POO`: BFS `POO, EDD, BD1, IS1, AAL, SOP, BD2`; DFS `POO, EDD, AAL, SOP, BD1, BD2, IS1` |
| Vértice aislado | `ETI` (Ética Profesional) |
| Ciclo detectado | Registrar `AAL → IPR` se rechaza: `IPR → POO → EDD → AAL → IPR` |
| Grupos sin relación | Software, `ETI`, `{DIB, TOP, GEO, EST}` y `{QUI, MAT}` |

## 4. Diagrama de clases

![Diagrama de clases](docs/img/clases.png)

El menú (`ui`) solo conversa con `PlataformaEducativa` (`service`), que contiene el árbol (`Tree<ElementoAcademico>`)
y el grafo (`Graph<Asignatura>`). Cómo leerlo y un recorrido de ejemplo desde el menú hasta el modelo:
[docs/diagrama-clases.md](docs/diagrama-clases.md).

## 5. Cómo ejecutarlo

Requisito: **JDK 17 o posterior**. Maven **no** hace falta: el proyecto trae Maven Wrapper.

| Modo | Orden |
|---|---|
| Windows, sin Docker | `.\run.ps1` (con pruebas: `.\run.ps1 -Pruebas`) |
| Linux, macOS o Git Bash, sin Docker | `./run.sh` (con pruebas: `./run.sh --pruebas`) |
| Con Docker | `docker build -t plataforma-educativa .` y luego `docker run -it --rm plataforma-educativa` |
| En la nube | Abrir el repositorio en **GitHub Codespaces** (usa `.devcontainer/`) y ejecutar `./run.sh` |
| Desde un IDE | Abrir la carpeta como proyecto Maven y ejecutar `co.edu.unicartagena.plataforma.Main` |

Los scripts buscan el JDK en `JAVA_HOME`, en el `PATH` y en las carpetas de instalación habituales,
**solo compilan si el código cambió** y ajustan la consola a UTF-8 solo mientras corre la aplicación.

Pruebas automáticas: `.\mvnw.cmd test` (Windows) o `./mvnw test`. Son **47 pruebas JUnit 5**: árbol, grafo, integración, dibujos y lectura de la consola.
La integración continua (`.github/workflows/ci.yml`) las corre con **Java 17, 21 y 25** y construye y ejecuta la imagen Docker.

### Requisitos mínimos y consumo medido

Pensado para equipos modestos, como un portátil Intel Core i3 de 2 núcleos con 8 GB de RAM. Las cifras
se midieron con un JDK 17 en Windows:

| | Mínimo | Medido con Java 17 |
|---|---|---|
| Java | **JDK 17** (cualquier versión posterior también sirve: probado con 17, 21, 22 y 25) | Bytecode de Java 17 (`release 17`) |
| Windows | Windows 10 con Windows PowerShell 5.1 (no necesita PowerShell 7) | `run.ps1` probado en 5.1 |
| Maven | No hace falta: lo descarga el wrapper la primera vez (necesita internet una vez) | Descarga de 9 MB con TLS 1.2 |
| Memoria de la aplicación | `-Xmx64m` | La sesión completa usa unos **42 MB** reales y funciona hasta con 16 MB de heap |
| Memoria al compilar y probar | Maven `-Xmx256m`, pruebas `-Xmx128m` | Unos **320 MB** en total, **22 s** |
| Arranque sin cambios en el código | — | Unos **5 s** con `.\run.ps1` (no recompila) |

## 6. Menú

Así arranca la aplicación (captura real de la consola):

![Menú de la aplicación](docs/img/menu.png)

| # | Opción | Estructura |
|---|---|---|
| 1 | Registrar programa, semestre, asignatura o unidad | Árbol: insertar bajo un padre |
| 2 | Ver la estructura académica completa | Árbol: dibujo |
| 3 | Buscar un elemento académico por código | Árbol: búsqueda |
| 4 | Modificar datos de un elemento académico | Árbol: modificar sin romper relaciones |
| 5 | Eliminar un elemento académico (con todo su contenido) | Árbol + grafo: cascada |
| 6 | Consultar el contenido directo de un elemento | Árbol: hijos |
| 7 | Consultar a qué pertenece un elemento | Árbol: padre y ruta |
| 8 | Consultar nivel y altura | Árbol |
| 9 | Recorrer la estructura (preorden, postorden, por niveles) | Árbol: recorridos |
| 10 | Mover una asignatura a otro semestre | Árbol: cambiar de padre |
| 11 | Registrar asignatura nueva en un semestre y en la red | Árbol + grafo: vértice nuevo |
| 12 | Registrar prerrequisito entre asignaturas | Grafo: arista dirigida, rechaza ciclos |
| 13 | Eliminar prerrequisito | Grafo: quitar arista |
| 14 | Retirar asignatura del plan | Grafo + árbol: eliminar vértice |
| 15 | Consultar prerrequisitos y asignaturas que habilita | Grafo: vecinos y grados |
| 16 | Verificar si una asignatura es prerrequisito directo de otra | Grafo: conexión directa |
| 17 | Recorrido BFS | Grafo |
| 18 | Recorrido DFS | Grafo |
| 19 | Cadena de prerrequisitos más corta | Grafo: BFS con camino |
| 20 | ¿Qué debo aprobar antes de...? | Grafo: BFS inverso |
| 21 | Verificar plan de estudios: ciclos y orden sugerido | Grafo: ciclos y orden topológico |
| 22 | Grupos de asignaturas sin relación entre sí | Grafo: componentes |
| 23 | Información completa del sistema | Ambos, incluida la lista de adyacencia |
| 24 | Comparar BFS y DFS desde la misma asignatura | Grafo |
| 25 | Exportar imágenes del árbol y del grafo | Ambos: `arbol.svg` y `grafo.svg` en la carpeta `diagramas/` (no se versiona) |

## 7. Organización del código

```text
src/main/java/co/edu/unicartagena/plataforma/
├── model/     Entidades del dominio: Facultad, Programa, Semestre, Asignatura, UnidadAcademica
├── tree/      Árbol general propio: TreeNode, Tree, TreeVisit, TreePrinter, Identificable
├── graph/     Grafo dirigido propio con lista de adyacencia: Graph, GraphVisit
├── service/   Lógica que integra ambas estructuras: PlataformaEducativa, DibujoSvg y los tipos de resultado
├── data/      Datos de demostración de la facultad: DatosIniciales
├── ui/        Interacción por consola: MenuPlataforma, Consola
└── Main.java  Solo conecta datos y menú
```

No se usa ninguna librería de árboles ni de grafos. Las colecciones de Java (`List`, `Map`, `Set`,
`Queue`, `Deque`) sirven de apoyo para construir las estructuras.
