# Arena de Batalla POO 

![Java](https://img.shields.io/badge/Java-SE%2017%2B-orange?style=for-the-badge&logo=openjdk)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing%20(MVC)-blue?style=for-the-badge)
![MySQL](https://img.shields.io/badge/MySQL-XAMPP-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Hibernate](https://img.shields.io/badge/ORM-Hibernate%206%20%2F%20Jakarta%20JPA-59666C?style=for-the-badge&logo=hibernate)
![NetBeans](https://img.shields.io/badge/IDE-Apache%20NetBeans-1B6AC6?style=for-the-badge&logo=apachenetbeanside)

Aplicación de escritorio desarrollada en **Java SE / Swing** bajo el patrón arquitectónico **Modelo–Vista–Controlador (MVC)** que evoluciona un simulador de combate por turnos hacia un sistema integral con gestión **CRUD**, configuración dinámica de atributos de clase, validación dual mediante **Expresiones Regulares (Regex)** y **persistencia híbrida** en base de datos relacional (**JDBC nativo + Jakarta Persistence / Hibernate ORM**).

---

## Características Principales

* ** Arquitectura MVC Estricta:** Separación total de responsabilidades en paquetes (`modelo`, `persistencia`, `validacion`, `vista`, `controlador`, `principal`). La vista (`JFrame`) es 100% pasiva y arranca de forma segura en el *Event Dispatch Thread* (`SwingUtilities.invokeLater`).
* ** Jerarquía Polimórfica (10 Subclases):** Clase abstracta `PersonajeBase` extendida por 10 arquetipos únicos con atributos encapsulados, constructores sobrecargados, diálogo dinámico de personalización y sobrescritura polimórfica (`@Override`) en sus habilidades especiales.
* ** Validación Dual y Manejo de Excepciones:**
  * *Preventiva (Vista):* Bloqueo de caracteres no numéricos en tiempo real (`KeyListener` + `e.consume()`).
  * *Semántica (Controlador/Validador):* Verificación mediante `Pattern` y `Matcher` para IDs (`PER-000`), nombres, extensiones de imagen y rangos estadísticos.
* ** Persistencia Dual (JDBC + Hibernate ORM):**
  * **JDBC Nativo (`PersonajeDAO`):** Operaciones CRUD parametrizadas (`PreparedStatement`), `try-with-resources`, transacciones atómicas (`setAutoCommit(false)` / `rollback()`) y reconstrucción polimórfica de las 10 subclases desde `ResultSet`.
  * **Hibernate 6 / Jakarta Persistence (`BatallaHibernateDAO`):** Mapeo objeto-relacional de la entidad `@Entity HistorialBatalla`, sincronización automática de esquema (`hbm2ddl.auto=update`) y consultas JPQL.

---

##  Catálogo de Combatientes (10 Subclases)

| # | Subclase | Atributos Propios Encapsulados | Habilidad Especial (`@Override`) |
| :-: | :--- | :--- | :--- |
| **1** | `Orco` | `colmillos`, `tamano`, `color`, `aditamento` | `wagh()` — Aumenta fuerza por grito de guerra e inflige daño físico potenciado. |
| **2** | `Ninfa` | `elemento`, `nivelSeduccion`, `experiencia` | `seduccionYUlti()` — Reduce la defensa rival y libera una descarga elemental. |
| **3** | `Polinene` | `cantidadPolimonedas`, `inteligencia`, `tamear` | `estudiarYTamearBurrito()` — Eleva inteligencia/poder y ejecuta ataque estratégico IPN. |
| **4** | `Arquero` | `rango`, `municion` | `disparoPerforante()` — Ataque a distancia que ignora parte de la defensa enemiga. |
| **5** | `Bardo` | `inspiracion` | `buffEInspirar()` — Melodía que regenera HP (`curar()`) y potencia el ataque. |
| **6** | `Golem` | `resistencia`, `elemento` | `mitosisYHivemind()` — Incrementa su defensa y regenera puntos de vida. |
| **7** | `Saiyan` | `cola`, `celulasZ`, `zenkai`, `ki` | `cargarKiYTransformar()` — Multiplica fuerza y poder (bono *Zenkai* si HP < 30%). |
| **8** | `Caballero` | `armadura`, `resistencia`, `escudo`, `criaturaApoyo` | `bloquearYMontarCriatura()` — Mitiga daño con escudo y embiste con su montura. |
| **9** | `Barbaro` | `estamina`, `resistencia`, `armaAdicional` | `furiaDobleArma()` — Sacrifica defensa para desatar daño crítico con ambas armas. |
| **10** | `Stand` | `rango`, `tipo`, `frase`, `usuario` | `manifestarRafaga()` — Invoca al Stand con su frase insignia y golpea en ráfaga. |

---
## Instalación y Ejecución Local
1. Prerrequisitos
JDK 17 o superior.

Apache NetBeans (Proyecto Java with Ant).

XAMPP (Módulo MySQL / MariaDB activo).

2. Configurar la Base de Datos
Inicia MySQL (y Apache si usarás phpMyAdmin) desde el Panel de Control de XAMPP.

Importa o ejecuta el contenido del archivo arena_poo.sql en phpMyAdmin o en la consola MySQL para crear la base arena_poo, el usuario dedicado arena_user y las tablas personajes e historial_batallas.

(Nota de puerto): Verifica el puerto asignado a MySQL en XAMPP (3306 por defecto o 3307) y asegúrate de que coincida en ConexionBD.java y src/META-INF/persistence.xml.

3. Abrir y Ejecutar en NetBeans
Clona este repositorio:

Bash
git clone [https://github.com/tu-usuario/ArenaBatallaPOO_MVC.git](https://github.com/tu-usuario/ArenaBatallaPOO_MVC.git)
Abre el proyecto en Apache NetBeans (File -> Open Project).

Verifica que los archivos .jar dentro de lib/ estén vinculados en Properties -> Libraries con ruta relativa.

Ejecuta la clase principal.Main (Shift + F6).

---

##  Estructura del Proyecto

```text
ArenaBatallaPOO_MVC/
├── arena_poo.sql                  # Script DDL de creación de BD, usuario y tablas
├── lib/                           # Dependencias (.jar): MySQL Connector/J + Hibernate Core 6
├── recursos/                      # Avatares (.png / .jpg) de los combatientes
└── src/
    ├── META-INF/
    │   └── persistence.xml        # Descriptor de unidad de persistencia (Jakarta / Hibernate)
    ├── modelo/
    │   ├── PersonajeBase.java     # Clase abstracta base y contratos polimórficos
    │   ├── Orco.java ... Stand.java # 10 subclases concretas
    │   ├── HistorialBatalla.java  # Entidad ORM (@Entity)
    │   └── GestorArenaModelo.java # Repositorio sincronizado con DAOs
    ├── persistencia/
    │   ├── ConexionBD.java        # Fábrica de conexiones JDBC
    │   ├── PersonajeDAO.java      # CRUD SQL parametrizado + Reconstrucción polimórfica
    │   └── BatallaHibernateDAO.java # Persistencia ORM con EntityManager y JPQL
    ├── validacion/
    │   └── ValidadorPersonaje.java # Validación con expresiones regulares (Regex)
    ├── vista/
    │   └── ArenaBatallaVista.java # Interfaz gráfica Swing (CRUD + Arena de Combate)
    ├── controlador/
    │   └── ArenaControlador.java  # Manejo de eventos, diálogos dinámicos y try-catch
    └── principal/
        └── Main.java              # Punto de entrada en EDT
