# Plataforma Educativa: árboles y grafos

**Estructuras de Datos, Unidad 4 (examen final).** Universidad de Cartagena, Ingeniería de Software.
**Caso 6: Plataforma Educativa.** Estudiante: Rosary Elyn Carmona Navarro.

Una sola aplicación Java de consola que administra la **estructura académica** de una facultad
(facultad → programas → semestres → asignaturas → unidades) con un **árbol general**, y los
**prerrequisitos entre asignaturas** con un **grafo dirigido** implementado con lista de adyacencia.
La asignatura es el punto de unión: es un nodo del árbol y, a la vez, un vértice del grafo.
Es **el mismo objeto** en las dos estructuras.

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

Árbol real de la aplicación (opción 2 del menú): **40 nodos, 5 niveles, altura 4, 28 hojas**.

```text
[Facultad] FING - Facultad de Ingeniería
├── [Programa] ISW - Ingeniería de Software
│   ├── [Semestre] ISW-S1 - Semestre I
│   │   ├── [Asignatura] IPR - Introducción a la Programación
│   │   ├── [Asignatura] CDI - Cálculo Diferencial
│   │   ├── [Asignatura] MDI - Matemáticas Discretas
│   │   └── [Asignatura] LEC - Lectura y Escritura Académica
│   ├── [Semestre] ISW-S2 - Semestre II
│   │   ├── [Asignatura] POO - Programación Orientada a Objetos
│   │   │   ├── [Unidad] POO-U1 - Clases y objetos
│   │   │   ├── [Unidad] POO-U2 - Herencia y polimorfismo
│   │   │   └── [Unidad] POO-U3 - Excepciones y colecciones
│   │   ├── [Asignatura] CIN - Cálculo Integral
│   │   ├── [Asignatura] ALI - Álgebra Lineal
│   │   └── [Asignatura] FME - Física Mecánica
│   ├── [Semestre] ISW-S3 - Semestre III
│   │   ├── [Asignatura] EDD - Estructuras de Datos
│   │   │   ├── [Unidad] EDD-U1 - Complejidad y recursividad
│   │   │   ├── [Unidad] EDD-U2 - Estructuras lineales
│   │   │   ├── [Unidad] EDD-U3 - Colecciones de Java
│   │   │   └── [Unidad] EDD-U4 - Árboles y grafos
│   │   ├── [Asignatura] BD1 - Bases de Datos I
│   │   ├── [Asignatura] CVE - Cálculo Vectorial
│   │   └── [Asignatura] PYE - Probabilidad y Estadística
│   └── [Semestre] ISW-S4 - Semestre IV
│       ├── [Asignatura] AAL - Análisis de Algoritmos
│       ├── [Asignatura] IS1 - Ingeniería de Software I
│       ├── [Asignatura] BD2 - Bases de Datos II
│       ├── [Asignatura] SOP - Sistemas Operativos
│       └── [Asignatura] ETI - Ética Profesional
└── [Programa] ICV - Ingeniería Civil
    ├── [Semestre] ICV-S1 - Semestre I
    │   ├── [Asignatura] DIB - Dibujo de Ingeniería
    │   ├── [Asignatura] GEO - Geometría Descriptiva
    │   └── [Asignatura] QUI - Química General
    └── [Semestre] ICV-S2 - Semestre II
        ├── [Asignatura] TOP - Topografía
        │   └── [Unidad] TOP-U1 - Planimetría
        ├── [Asignatura] EST - Estática
        └── [Asignatura] MAT - Materiales de Construcción
```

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

Grafo real de la aplicación (diagrama generado por la opción 25 del menú): **23 vértices y 22 aristas**.

```mermaid
flowchart LR
    subgraph G0["ISW · Semestre I"]
        IPR["IPR<br/>Introducción a la Programación"]
        CDI["CDI<br/>Cálculo Diferencial"]
        MDI["MDI<br/>Matemáticas Discretas"]
        LEC["LEC<br/>Lectura y Escritura Académica"]
    end
    subgraph G1["ISW · Semestre II"]
        POO["POO<br/>Programación Orientada a Objetos"]
        CIN["CIN<br/>Cálculo Integral"]
        ALI["ALI<br/>Álgebra Lineal"]
        FME["FME<br/>Física Mecánica"]
    end
    subgraph G2["ISW · Semestre III"]
        EDD["EDD<br/>Estructuras de Datos"]
        BD1["BD1<br/>Bases de Datos I"]
        CVE["CVE<br/>Cálculo Vectorial"]
        PYE["PYE<br/>Probabilidad y Estadística"]
    end
    subgraph G3["ISW · Semestre IV"]
        AAL["AAL<br/>Análisis de Algoritmos"]
        IS1["IS1<br/>Ingeniería de Software I"]
        BD2["BD2<br/>Bases de Datos II"]
        SOP["SOP<br/>Sistemas Operativos"]
        ETI["ETI<br/>Ética Profesional"]
    end
    subgraph G4["ICV · Semestre I"]
        DIB["DIB<br/>Dibujo de Ingeniería"]
        GEO["GEO<br/>Geometría Descriptiva"]
        QUI["QUI<br/>Química General"]
    end
    subgraph G5["ICV · Semestre II"]
        TOP["TOP<br/>Topografía"]
        EST["EST<br/>Estática"]
        MAT["MAT<br/>Materiales de Construcción"]
    end
    IPR --> POO
    CDI --> CIN
    CDI --> FME
    MDI --> ALI
    MDI --> EDD
    MDI --> AAL
    LEC --> IS1
    POO --> EDD
    POO --> BD1
    POO --> IS1
    CIN --> CVE
    CIN --> PYE
    ALI --> CVE
    EDD --> AAL
    EDD --> SOP
    BD1 --> BD2
    BD1 --> IS1
    PYE --> AAL
    DIB --> TOP
    GEO --> TOP
    GEO --> EST
    QUI --> MAT
```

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

## 4. Cómo ejecutarlo

Requisito: **JDK 17 o posterior**. Maven **no** hace falta: el proyecto trae Maven Wrapper.

| Modo | Orden |
|---|---|
| Windows, sin Docker | `.\run.ps1` (con pruebas: `.\run.ps1 -Pruebas`) |
| Linux, macOS o Git Bash, sin Docker | `./run.sh` (con pruebas: `./run.sh --pruebas`) |
| Con Docker | `docker build -t plataforma-educativa .` y luego `docker run -it --rm plataforma-educativa` |
| En la nube | Abrir el repositorio en **GitHub Codespaces** (usa `.devcontainer/`) y ejecutar `./run.sh` |
| Desde un IDE | Abrir la carpeta como proyecto Maven y ejecutar `co.edu.unicartagena.plataforma.Main` |

Los scripts buscan el JDK en `JAVA_HOME`, en el `PATH` y en las carpetas de instalación habituales, y
ajustan la consola a UTF-8 solo mientras corre la aplicación.

Pruebas automáticas: `.\mvnw.cmd test` (Windows) o `./mvnw test`. Son **43 pruebas JUnit 5**: árbol, grafo e integración.

## 5. Menú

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
| 25 | Exportar diagramas (Mermaid) | Ambos, a la carpeta `diagramas/` |

## 6. Organización del código

```text
src/main/java/co/edu/unicartagena/plataforma/
├── model/     Entidades del dominio: Facultad, Programa, Semestre, Asignatura, UnidadAcademica
├── tree/      Árbol general propio: TreeNode, Tree, TreeVisit, TreePrinter, Identificable
├── graph/     Grafo dirigido propio con lista de adyacencia: Graph, GraphVisit
├── service/   Lógica que integra ambas estructuras: PlataformaEducativa, ExportadorDiagramas
├── data/      Datos de demostración de la facultad: DatosIniciales
├── ui/        Interacción por consola: MenuPlataforma, Consola
└── Main.java  Solo conecta datos y menú
```

No se usa ninguna librería de árboles ni de grafos. Las colecciones de Java (`List`, `Map`, `Set`,
`Queue`, `Deque`) sirven de apoyo para construir las estructuras.
