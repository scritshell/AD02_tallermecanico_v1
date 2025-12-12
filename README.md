# Tarea: Taller mecánico
## Profesor: Andrés Rubio del Río
## Alumno: Sebastian Csibi

Nuestro cliente ha quedado fascinado con el spring llevado a cabo en la fase anterior. Por tal motivo, quiere dar un paso más en dicho proyecto para lo cual  nos pide que añadamos persistencia a los datos pero usando una base de datos relacional. 

Por tal motivo, se añadirá al modelo que teníamos de ficheros, un modelo de base de datos. Además, el cliente ha añadido un nuevo requerimiento: quiere que la aplicación no permita borrar un cliente o un vehículo si existe algún trabajo para dicho cliente o vehículo.

En definitiva, lo que nos pide el cliente es lo siguiente:

Que la aplicación almacene los datos en una base de datos creada para tal efecto.
La base de datos debe estar implementada en MySQL.
Acomodar el proyecto para que gradle gestione la dependencia con el driver para java de MySQL en su última versión.
Modificar el proyecto para que se puedan ejecutar las dos versiones: ficheros y bases de datos.
Gestionar los clientes para que su persistencia se lleve a cabo por medio de dicha BD.
Gestionar los vehículos para que su persistencia se lleve a cabo por medio de dicha BD.
Gestionar los trabajos para que su persistencia se lleve a cabo por medio de dicha BD.
Impedir el borrado de un cliente si éste tiene ya un trabajo realizado.
Impedir el borrado de una vehículo si éste tiene ya un trabajo realizado.
Para todo ello, al proyecto se añadirá un nuevo paquete mysql con todo lo necesario para lograr dicha persistencia. 

Para abordar dicho spring te muestro el diagrama de clases (en el que cuando se expresa cardinalidad * queremos expresar que se hará uso de listas) para el mismo y poco a poco te iré explicando los diferentes pasos a realizar:



![Diagrama de clases de la tarea](src/main/resources/uml/tallerMecanico.png)


#### Primeros Pasos
1. Modifica el archivo `README.md` para que incluya tu nombre en el apartado "Alumno".
2. Realiza tu primer commit.

Paquete mysql

Crea un nuevo paquete en la capa negocio llamado mysql.
Crea la clase FuenteDatosFicherosMySQL que deberá implementar la interfaz IFuenteDatos, tal y como se indica en el diagrama. Esta clase será la encargada de implementar el patrón fábrica, devolviendo en cada caso el resultado de crear la clase que hace referencia a su nombre:
Método crearClientes devolverá una instancia de tipo Clientes del paquete ficheros.
Método crearVehiculos devolverá una instancia de tipo Vehiculos del paquete ficheros.
Método crearTrabajos devolverá una instancia de tipo Trabajos del paquete ficheros.
Realiza un commit.
Crea la clase Clientes con los atributos y métodos indicados a continuación:
Crea el atributo instancia para aplicar el patrón singleton. 
Crea el atributo conexion.
El método getInstancia para aplicar el patrón singleton a la clase.
El Método comenzar que deberá realizar la conexión con la base de datos y asignar dicha conexión al atributo conexion.
El Método terminar que deberá cerrar la conexión con la base de datos.
El Método get que devuelve una lista de los clientes existentes en la base de datos.
El Método insertar que deberá añadir un nuevo cliente a la base de datos.
El Método modificar que actualizará el nombre y/o teléfono del cliente recibido como parámetro en la base de datos.
El Método buscar que deberá devolver el resultado de encontrar en la base de datos al cliente pasado como parámetro.
El Método borrar que deberá eliminar de la base de datos el cliente pasado como parámetro.
Realiza un commit.

Crea la clase Vehiculos con los atributos y métodos indicados a continuación:
Crea el atributo instancia para aplicar el patrón singleton.  
Crea el atributo conexion.
El método getInstancia para aplicar el patrón singleton a la clase.
El método comenzar que deberá realizar la conexión con la base de datos y asignar dicha conexión al atributo conexion.
El método terminar que deberá cerrar la conexión con la base de datos.
El método get que devuelve una lista de los vehículos existentes en la base de datos.
El método insertar que deberá añadir un nuevo vehículo a la base de datos.
El método buscar que deberá devolver el resultado de encontrar en la base de datos al vehículo pasado como parámetro.
El método borrar que deberá eliminar de la base de datos el vehículo pasado como parámetro.
Realiza un commit.

Crea la clase Trabajos con los atributos y métodos indicados a continuación:
Crea el atributo instancia para aplicar el patrón singleton.
Crea el atributo conexion.
Implementa el método getInstancia para aplicar el patrón singleton a la clase.
El método comenzar que deberá realizar la conexión con la base de datos y asignar dicha conexión al atributo conexion.
El método terminar que deberá cerrar la conexión con la base de datos.
El método get que devuelve una lista de los trabajos existentes en la base de datos.
El método insertar que deberá añadir un nuevo trabajo a la base de datos.
El método buscar que deberá devolver el resultado de encontrar en la base de datos el trabajo pasado como parámetro.
El método borrar que deberá eliminar de la base de datos el trabajo pasado como parámetro.
Realiza un commit.

Paquete modelo

Actualiza la clase FactoriaFuenteDatos para que contemple la opción de bases de datos MySQL. Este enumerado implementa el patrón método de fabricación para la fuente de datos que se va a tener: MYSQL.
Realiza un commit.

Main 

Modifica el método procesarArgumentosFuenteDatos que creará un modelo cuya fuente de datos será la que se indique a través de los parámetros de la aplicación. Si el parámetro es -fdmysql, se creará un modelo cuya fuente de datos será de tipo MYSQL. En caso de no indicar ninguna fuente de datos, por defecto, se considerará que se operará sobre ficheros JSON.

Realiza el commit correspondiente.

Finalmente, realiza el push hacia tu repositorio remoto en GitHub.
Se valorará:

La nomenclatura del repositorio de GitHub y del archivo entregado sigue las indicaciones de entrega.
La indentación debe ser correcta en cada uno de los apartados.
El nombre de las variables debe ser adecuado.
Se debe utilizar la clase Entrada para realizar la entrada por teclado.
El proyecto debe pasar todas las pruebas que van en el esqueleto del mismo y toda entrada del programa será validada para evitar que el programa termine abruptamente debido a una excepción.
Se debe utilizar los comentarios adecuados.
Se valorará la correción ortográfica tanto en los comentarios como en los mensajes que se muestran al usuario.


