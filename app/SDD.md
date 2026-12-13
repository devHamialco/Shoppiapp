# SDD — Aplicación de supermercado navideño

## 1. Propósito

Este documento define el alcance funcional y el diseño inicial de una aplicación Android de supermercado, desarrollada en Kotlin con fines de aprendizaje. La aplicación permite crear una cuenta local, consultar un catálogo de 25 productos, administrar un carrito y simular pedidos con estados temporales.

El agente de programación debe revisar primero el proyecto existente y conservar su estructura, dependencias y tecnología de interfaz. No debe reemplazar la interfaz actual ni modificar versiones del SDK o dependencias sin una necesidad concreta. Si el proyecto está vacío, puede proponer una implementación sencilla compatible con Kotlin y la configuración instalada de Android Studio.

## 2. Alcance y supuestos

- Aplicación de demostración para un solo dispositivo. No hay servidor, sincronización entre dispositivos, pagos, inventario real ni operación real de entrega o pickup.
- Los datos se guardan localmente. La desinstalación de la app puede borrar esos datos; no se promete recuperación de cuenta.
- Se admite una cuenta local por instalación. Si todavía no existe, se muestra el registro; si existe, se muestra el inicio de sesión cada vez que se abre la aplicación.
- Los estados de pedido son simulados. Sus tiempos son de demostración y deben ser constantes configurables, no valores dispersos por la interfaz.
- La aplicación usa precios de ejemplo en MXN. Cada precio debe ser estable entre ejecuciones y estar dentro del rango de $30 a $500.
- Las imágenes del carrusel y del catálogo son recursos locales proporcionados en `@carrusel` y `@productos`. El agente debe inspeccionar los recursos existentes y reutilizarlos. Si faltan imágenes o no puede relacionarlas con productos, debe documentar la falta y evitar inventar rutas que rompan la compilación.

## 3. Usuarios y flujo principal

1. Primera apertura: mostrar formulario de registro si no hay cuenta local.
2. Registrar nombre, contraseña, teléfono y domicilio tras validar los campos.
3. En aperturas posteriores: mostrar inicio de sesión, sin mantener una sesión iniciada entre ejecuciones.
4. Tras iniciar sesión: abrir el feed principal.
5. Desde el feed: buscar productos, filtrar por categoría, ajustar cantidad y añadir productos al carrito.
6. Abrir “Mi Carrito”, revisar cantidades y total, y elegir “A domicilio” o “Pickup”.
7. Crear el pedido, vaciar el carrito mediante una operación consistente y abrir “Mis pedidos”.
8. Consultar el historial y cancelar únicamente pedidos que sigan en estado “Pendiente”.

## 4. Requisitos funcionales

### RF-01. Registro e inicio de sesión

- El registro solicita nombre, contraseña, teléfono celular y domicilio.
- Tras guardar la cuenta, llevar al usuario al inicio de sesión o iniciar sesión según el flujo ya establecido en el proyecto; no mostrar credenciales en pantalla ni en logs.
- Si hay una cuenta registrada, mostrar el inicio de sesión al abrir la app. Validar la contraseña y mostrar un error claro sin revelar datos sensibles.
- Incluir una acción para cerrar sesión desde el menú. Al cerrar sesión o cerrar la app, la siguiente apertura debe requerir la contraseña.
- No ofrecer recuperación de contraseña en esta versión porque no existe un servicio externo de identidad.

### RF-02. Feed y navegación

- Barra superior con tres acciones: carrito de supermercado para volver al feed principal, lupa para abrir/buscar y menú hamburguesa para ver las cinco categorías.
- Saludo personalizado con el nombre del usuario, por ejemplo: “Saludos, Miriam”.
- Carrusel debajo del saludo con las imágenes disponibles en `@carrusel`. Debe permitir deslizar entre imágenes y mantener proporciones sin deformarlas.
- Mostrar los productos en dos columnas desplazables. En pantallas estrechas, el contenido debe conservar legibilidad y no quedar cortado.
- Barra inferior fija con icono de canasta, el total de unidades en el carrito y el texto “artículos añadidos”. Pulsar cualquier parte de esta barra abre “Mi Carrito”. El contador comienza en cero.
- El botón de búsqueda abre un campo de texto. Filtrar por nombre del producto y, si es práctico, por categoría; la búsqueda no distingue mayúsculas de minúsculas. Permitir limpiar el campo y mostrar un estado vacío cuando no haya coincidencias.
- Seleccionar una categoría desde el menú filtra la cuadrícula y conserva una forma clara de volver a ver todos los productos.

### RF-03. Catálogo

El catálogo contiene cinco productos por categoría (25 en total):

| Categoría | Productos |
|---|---|
| Carnes | Pavo, pierna de cerdo, lomo de cerdo, bacalao, jamón |
| Abarrotes | Pasas, nuez, aceitunas, pasta, puré de papa |
| Panadería | Buñuelos, polvorones, panettone, pastel de frutas, galletas de jengibre |
| Bebidas | Sidra, rompope, chocolate de mesa, ponche de frutas, jugo de manzana |
| Desechables | Servilletas, platos desechables, vasos desechables, mantel desechable, charolas de aluminio |

Cada tarjeta muestra imagen, nombre, precio en MXN y controles de cantidad. El selector inicia en 1; permite reducir o aumentar la cantidad seleccionada sin bajar de 1. El botón de añadir incorpora al carrito la cantidad seleccionada. Al añadir un artículo que ya está en el carrito, sumar cantidades a la misma línea en lugar de crear duplicados.

Los nombres de producto deben ser datos visibles independientes del nombre del archivo de imagen. Relacionar cada producto con su recurso local de forma explícita. Los precios de demostración deben configurarse en un solo catálogo inicial y no regenerarse aleatoriamente al iniciar la app.

### RF-04. Mi Carrito

- Mostrar una línea por producto, con imagen, nombre, precio unitario, cantidad y subtotal de línea.
- Un botón “−” resta una unidad. Si la cantidad llega a cero, eliminar la línea inmediatamente. Un botón de basura elimina la línea completa.
- Recalcular el subtotal, el contador de unidades y el total inmediatamente después de cada cambio.
- Mostrar estado vacío y desactivar las acciones de compra cuando no haya productos.
- Mostrar al final el total y los botones “A domicilio” (icono de casa) y “Pickup” (icono de bandera).
- Guardar los cambios del carrito de forma persistente. Si la app se cierra antes de elegir el método, reabrirla y volver al feed, el carrito debe conservar sus productos y cantidades.
- Al confirmar cualquiera de los dos métodos, crear el pedido con una copia inmutable de los nombres, precios y cantidades vigentes en ese momento. Vaciar el carrito solo después de guardar correctamente el pedido.

### RF-05. Mis pedidos e historial

- Mostrar una lista de pedidos ordenada del más reciente al más antiguo.
- Cada tarjeta presenta identificador de pedido, fecha y hora, método de entrega, productos/resumen, total y estado actual.
- El identificador debe combinar fecha local y consecutivo, por ejemplo `PED-20261206-0001`. Debe ser único dentro de la base local.
- Estados permitidos: `Pendiente`, `En camino`, `Listo para recoger`, `Entregado` y `Cancelado`.
- El pedido inicia como `Pendiente` durante 1 minuto. Después pasa a `En camino` si es a domicilio o `Listo para recoger` si es Pickup. Ese estado intermedio dura 2 minutos y después pasa a `Entregado`.
- El botón “Cancelar pedido” solo está habilitado durante el estado `Pendiente`. Al cancelarlo, cambiar a `Cancelado` y detener las transiciones automáticas. Para cualquier otro estado, el botón queda deshabilitado y se explica brevemente por qué.
- El historial y las fechas se conservan en almacenamiento local aunque se cierre la app.
- Mantener estados como valores enumerados internos; presentar al usuario las etiquetas en español.

## 5. Reglas de negocio y cálculo

- El contador de la barra inferior representa unidades totales: suma de cantidades de todas las líneas del carrito; no representa número de tipos de producto.
- Calcular los importes con enteros en centavos (`priceCents`) o una representación decimal exacta; evitar operaciones monetarias con `Float` o `Double`.
- `subtotalLinea = precioUnitario × cantidad`; `totalPedido = suma de subtotales`.
- Guardar en cada detalle del pedido una instantánea del nombre, precio unitario y cantidad. Cambios posteriores al catálogo no modifican pedidos anteriores.
- La cancelación debe ser una actualización condicional: solo puede cambiar a `Cancelado` si el pedido sigue `Pendiente` al momento de guardar el cambio.
- Los estados temporales deben calcularse a partir de `createdAt` y los plazos persistidos, no de un contador en memoria. Al abrir “Mis pedidos” o reanudar la app, recalcular estados vencidos. Para esta demo no se requiere ejecutar tareas en segundo plano mientras la app está cerrada.
- Definir las duraciones como configuración: `PENDING_DURATION = 1 minuto`; `ACTIVE_DURATION = 2 minutos`.

## 6. Datos y persistencia

Usar la base de datos local del proyecto (preferentemente Room si ya está configurado o si la base está vacía). Separar acceso a datos de la interfaz mediante DAO/repositorio y mantener el estado de pantalla en la arquitectura ya presente (por ejemplo, ViewModel). Evitar colocar toda la lógica en una sola Activity o Composable.

Entidades mínimas sugeridas:

- `User`: id local, nombre visible, hash de contraseña, salt, teléfono, domicilio.
- `Product`: id estable, nombre, categoría, precio en centavos, referencia a imagen local.
- `CartItem`: id de producto, cantidad.
- `Order`: id, número legible, fecha de creación, método, estado, total en centavos, fechas de transición.
- `OrderItem`: id de pedido, id de producto de referencia opcional, nombre guardado, precio unitario guardado, cantidad y subtotal.

El catálogo puede inicializarse con datos estáticos locales al primer inicio. La información editable (cuenta, carrito, pedidos) debe persistir en la base local. Las operaciones de confirmar el pedido y vaciar el carrito deben ejecutarse como una sola transacción para no perder ni duplicar productos si ocurre un error.

## 7. Validación y privacidad

- Nombre: requerido, 3–60 letras Unicode; permitir espacios, acentos, guion y apóstrofo. Rechazar dígitos, solo espacios y nombres de menos de 3 letras, según la regla solicitada. Mostrar la validación junto al campo.
- Teléfono: requerido, solo dígitos, exactamente 10 dígitos para este prototipo mexicano. Usar teclado numérico y validar también al guardar, no solo en la interfaz.
- Contraseña: requerida, mínimo 8 caracteres; pedir confirmación en el registro. No guardar nunca la contraseña en texto plano ni mostrarla en logs. Guardar un hash derivado con salt aleatorio por usuario usando una función de derivación de contraseña reconocida; comparar hashes durante el inicio de sesión.
- Domicilio: requerido, entre 10 y 200 caracteres; permitir letras, números, espacios y signos habituales de dirección.
- Recortar espacios exteriores y evitar guardar formularios inválidos. Mantener los mensajes de error específicos y accesibles.
- Solicitar solo los datos necesarios. No pedir permisos de contactos, ubicación o llamadas: el teléfono y domicilio se capturan manualmente y la entrega es simulada.
- La app es educativa y local; no presentar el almacenamiento local como una solución adecuada para una tienda real con cuentas, datos personales y pedidos compartidos. Una versión real necesitaría backend, autenticación y controles de seguridad.

## 8. Diseño visual y accesibilidad

Usar exclusivamente estos colores exactos para la interfaz, controles e iconos funcionales:

| Uso sugerido | Color |
|---|---|
| Verde principal | `#064215` |
| Blanco / superficies claras | `#FFFFFF` |
| Rojo oscuro | `#9F0201` |
| Rojo de acento | `#C20B14` |
| Acento cálido | `#DB8A04` |
| Amarillo | `#FECD47` |
| Texto oscuro | `#530400` |

No introducir grises, tonos interpolados, degradados ni sombras que generen colores fuera de esta lista en la interfaz. Usar texto oscuro sobre amarillo y reservar texto blanco para fondos con contraste suficiente. Las ilustraciones de productos pueden conservar los colores necesarios para reconocer cada alimento u objeto; los iconos de navegación y acción sí deben limitarse a la paleta.

Incorporar franjas diagonales rojas y blancas inspiradas en bastones de caramelo como margen o detalle decorativo en zonas seleccionadas. Mantenerlas fuera del área táctil y del texto; no añadirlas a todas las tarjetas si saturan el feed. Usar botones con etiquetas, áreas táctiles cómodas, descripción accesible para iconos y tamaños de texto legibles. La interfaz debe adaptarse a distintas anchuras y respetar las áreas seguras del dispositivo.

## 9. Navegación y estados de pantalla

Pantallas mínimas: Registro, Inicio de sesión, Feed, Búsqueda (puede ser estado del Feed), Mi Carrito y Mis pedidos. Usar navegación consistente y permitir volver con la acción del sistema Android. Evitar pantallas duplicadas al tocar repetidamente los botones del navbar.

Cada pantalla debe contemplar estados de carga si aplica, contenido vacío, error recuperable y contenido normal. No mostrar pantalla en blanco si el catálogo o el historial están vacíos. Al volver de carrito o pedidos al feed, conservar categoría/búsqueda y carrito según corresponda.

## 10. Requisitos no funcionales

- Kotlin; no introducir un backend ni llamadas de red para las funciones descritas.
- Persistencia fiable frente a cierre forzado o reinicio del dispositivo.
- Operaciones de base de datos fuera del hilo principal.
- Interfaz fluida al desplazarse por el catálogo y el historial.
- Recursos de imagen comprimidos y escalados para el tamaño real de las tarjetas; evitar decodificar imágenes mayores de lo necesario.
- No incluir secretos, contraseñas ni datos personales en logs.
- Mantener el código legible y modular, con nombres coherentes y comentarios solo donde aclaren reglas no obvias.

## 11. Criterios de aceptación

1. En una instalación sin cuenta se muestra el registro; después de crearla, al volver a abrir la app se muestra el inicio de sesión.
2. El registro rechaza nombre inválido, teléfono con letras o longitud incorrecta, contraseña débil por longitud y domicilio vacío.
3. Una contraseña correcta permite acceder al feed; una incorrecta no lo permite.
4. El feed muestra saludo, carrusel, 25 productos en dos columnas, categorías, búsqueda y barra inferior.
5. Añadir un producto con cantidad N aumenta el carrito en N; añadirlo otra vez acumula la cantidad en la misma línea.
6. El contador inferior coincide con la suma de unidades. Restar la última unidad o eliminar una línea actualiza de inmediato el carrito, contador y total.
7. Cerrar la app antes del checkout no borra el carrito.
8. Elegir “A domicilio” o “Pickup” crea un pedido con fecha, número único, método y precios guardados, vacía el carrito y abre “Mis pedidos”.
9. Los estados pasan de Pendiente a su estado intermedio al minuto y a Entregado dos minutos después; el cálculo se conserva tras cerrar y reabrir la app.
10. Solo un pedido Pendiente puede cancelarse; cancelarlo impide sus transiciones automáticas posteriores.
11. El historial conserva pedidos y fechas y se muestra del más reciente al más antiguo.
12. Los elementos de interfaz respetan la paleta indicada y las franjas decorativas no ocultan texto ni controles.

## 12. Orden sugerido de implementación

1. Inspeccionar el proyecto y los recursos existentes; registrar framework de interfaz, configuración SDK y nombres reales de imágenes.
2. Crear modelos, catálogo inicial y persistencia local.
3. Implementar registro, validación e inicio de sesión.
4. Implementar feed, categorías, búsqueda y tarjetas de producto.
5. Implementar carrito persistente y cálculo de totales.
6. Implementar checkout local, historial, transición de estados y cancelación.
7. Aplicar paleta, franjas decorativas, accesibilidad y adaptación de pantalla.
8. Al terminar, informar archivos modificados, decisiones asumidas y cualquier recurso faltante. No afirmar que hay backend, pago o entrega reales.
