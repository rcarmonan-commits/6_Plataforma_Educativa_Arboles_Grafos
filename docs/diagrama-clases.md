# Diagrama de clases

![Diagrama de clases](img/clases.png)

El **menú** (`ui`) solo habla con el **servicio**. El servicio contiene un **árbol** (`Tree<ElementoAcademico>`)
y un **grafo** (`Graph<Asignatura>`). La **asignatura** es el objeto que vive en los dos: es un nodo del árbol
y un vértice del grafo.

## Cómo leerlo

| Relación en el diagrama | Significado en el código |
|---|---|
| `Facultad`, `Programa`, `Semestre`, `Asignatura` y `UnidadAcademica` heredan de `ElementoAcademico` | Todos los niveles comparten el código (identidad que no cambia) y el nombre (editable). |
| `ElementoAcademico` implementa `Identificable` | El árbol es genérico (`Tree<T extends Identificable>`) y solo exige un código para buscar, mover y eliminar. |
| `ElementoAcademico` usa `NivelAcademico` | El enum fija qué nivel puede colgar de cuál: un semestre solo contiene asignaturas. |
| `Tree` contiene la raíz `TreeNode`; `TreeNode` agrega 0..* `children` | Así se representan los hijos: cada nodo tiene una lista de nodos y una referencia a su padre. |
| `Graph` guarda `Map<T, List<T>>` | Es la lista de adyacencia: cada vértice con las asignaturas a las que apunta. |
| `PlataformaEducativa` contiene un `Tree` y un `Graph` | Los dos viven dentro del servicio, que los mantiene sincronizados. |
| `MenuPlataforma` usa `PlataformaEducativa` | La interfaz no toca el árbol ni el grafo directamente. |
| `Main` depende de `DatosIniciales` y `MenuPlataforma` | `Main` solo carga los datos y abre el menú. |

## Del menú al modelo: un ejemplo

**Opción 12 (Registrar prerrequisito):**

1. `MenuPlataforma.registrarPrerrequisito()` pide los dos códigos.
2. `PlataformaEducativa.registrarPrerrequisito()` busca las dos asignaturas **en el árbol** y llama a `Graph.cycleIfAdded()`.
3. Si hay ciclo, lanza `PrerrequisitoCircularException` y el menú muestra el ciclo.
4. Si no hay ciclo, `Graph.addEdge()` agrega el destino a la lista del prerrequisito. Después el servicio consulta los
   semestres en el árbol y advierte si el orden es extraño.

**Opción 5 (Eliminar un elemento académico):**

1. `MenuPlataforma.eliminarElemento()` pide el código y muestra lo que se eliminaría (`previsualizarEliminacion`).
2. Con la confirmación, `PlataformaEducativa.eliminarElemento()` llama a `Tree.remove()`, que desenlaza el subárbol
   y devuelve todo lo eliminado.
3. Cada `Asignatura` eliminada sale también del grafo con `Graph.removeVertex()`, que borra sus aristas de salida
   y de entrada.

## Cómo se genera

La imagen se genera con [diagrama-clases.js](diagrama-clases.js) (`node docs/diagrama-clases.js`), que escribe
`img/clases.svg`. Las clases y sus miembros se tomaron del código fuente; si el código cambia, se actualiza ese
archivo y se vuelve a generar.
