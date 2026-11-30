# Exam Rush – EETAC Edition · Backend + Web

Backend del proyecto de DSA. Sigue la estructura de la plantilla del profesor
([rest-example](https://github.com/EETAC-ENTEL-DSA/rest-example)): **Jersey + Grizzly + Swagger**,
sin Spring, con las clases y la lógica hechas a mano.

La app Android está en otro repositorio: **ExamRush-Android**.

## Cómo arrancarlo

1. Abrir la carpeta en IntelliJ (detecta el `pom.xml` de Maven).
2. Ejecutar `src/main/java/edu/upc/dsa/Main.java` (botón ▶).
3. Abrir en el navegador:
   - Web: <http://localhost:8080/>
   - Swagger: <http://localhost:8080/swagger/>
   - API: <http://localhost:8080/dsaApp/>

Tests: `mvn test`.

## Estructura

```
src/main/java/edu/upc/dsa/
├── Main.java                  Arranca Grizzly, la API (/dsaApp) y la web (./public)
├── MyExceptionMapper.java     Errores no controlados -> JSON {status, mensaje}
├── domain/
│   ├── models/                Jugador, Objeto, Partida, Inventario
│   ├── repository/            ExamRushManager (interfaz) + ExamRushManagerImpl (Singleton en memoria)
│   ├── requests/              Lo que recibe la API (RegistroRequest, LoginRequest, ...)
│   └── to/                    Lo que devuelve la API (JugadorTO sin contraseña, RankingTO, ErrorTO, ...)
├── exceptions/                Una excepción por cada error, con su código HTTP
├── services/                  Servicios REST con anotaciones de Swagger
└── util/PasswordUtils.java    Cifrado SHA-256 de las contraseñas
public/
├── *.html                     Páginas de la web (sin estilos)
├── js/                        JavaScript de cada página + api.js común
└── swagger/                   Swagger UI (de la plantilla del profesor)
```

Los datos se guardan **en memoria** (listas de Java), como en la plantilla.
Al parar el servidor se pierden. La base de datos se añadirá más adelante.

## API (base `/dsaApp`)

| Método y ruta | Uso | Éxito |
|---|---|---|
| `POST /usuarios/registro` | `{nombre, email, password, password2}` (las dos contraseñas deben coincidir) | 201 |
| `POST /usuarios/login` | `{email, password}` | 200 |
| `GET /tienda/objetos` | Catálogo | 200 |
| `POST /tienda/compras` | `{jugadorId, objetoId, cantidad}` | 200 |
| `POST /tienda/devoluciones` | `{jugadorId, objetoId, cantidad}` | 200 |
| `GET /jugadores/{id}` | Perfil y saldo | 200 |
| `GET /jugadores/{id}/inventario` | Inventario | 200 |
| `GET /jugadores/{id}/partidas` | Últimas 10 partidas | 200 |
| `POST /partidas` | `{jugadorId, puntuacion, duracionSegundos}` | 201 |
| `GET /ranking?limite=10` | Mejores puntuaciones | 200 |

Errores: `400` datos incorrectos · `401` login incorrecto · `404` no existe · `409` email repetido,
saldo/existencias insuficientes o devolución no permitida. Formato: `{"status":409,"mensaje":"..."}`.

## Reglas provisionales

- Cada jugador empieza con 100 puntos de saldo.
- Nota de examen según la puntuación: 0–39 → 0 · 40–59 → 5 · 60–79 → 7 · 80–99 → 9 · 100 o más → 10.
