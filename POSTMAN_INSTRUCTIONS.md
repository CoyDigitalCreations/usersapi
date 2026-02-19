# Instrucciones para usar la colección de Postman

## Importar la colección
1. Abre Postman
2. Click en "Import" → "Upload Files"
3. Selecciona `UsersAPI.postman_collection.json`
4. (Opcional) Importa también `UsersAPI.postman_environment.json`

## Probar los endpoints
1. Inicia la aplicación: `mvn spring-boot:run`
2. En Postman, selecciona el entorno "Users API - Local"
3. Ejecuta las peticiones en orden:
   - Primero: "POST - Crear usuario" para obtener un ID
   - Luego: "Login" para autenticar
   - Después: Las consultas GET que desees probar

## Nota sobre filtros
Los filtros ya están correctamente codificados con %2B en lugar de +, 
por lo que funcionarán directamente sin configuración adicional.