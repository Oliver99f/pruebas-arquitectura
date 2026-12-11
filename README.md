# Pruebas de validación en arquitectura de software

Proyecto de laboratorio para ISWZ2202. Requiere JDK 17 o posterior, Maven 3.9 y acceso a Maven Central para descargar dependencias. Para PostgreSQL se requiere Docker en ejecución con contenedores Linux.

Abre la carpeta que contiene `pom.xml` en IntelliJ como proyecto Maven. Ejecuta estos comandos desde esa carpeta.

## A. Pruebas unitarias con JUnit 5, Mockito y PIT

Se eligieron tasas ilustrativas porque la consigna deja esos valores abiertos. Se aplica una sola tasa al monto completo.

| Monto | Tasa |
| --- | ---: |
| Desde 0 hasta menos de 100 | 2 % |
| Desde 100 hasta menos de 500 | 5 % |
| Desde 500 | 8 % |

Los importes se calculan con `BigDecimal` y se redondean a dos decimales con `HALF_UP`. Las pruebas comprueban los límites, el redondeo hacia arriba y hacia abajo y los montos inválidos. Mockito suministra tasas conocidas y verifica cuál se consultó. La modalidad elegida produce saltos de comisión al cruzar los límites. Una regla progresiva requeriría otro cálculo.

```powershell
mvn "-Dtest=CommissionServiceTest" test
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```

Abre `target/pit-reports/index.html`. Revisa si las pruebas detectaron los mutantes que cambian las comparaciones de los límites. Registra la puntuación que muestre tu ejecución.

## B. Integración de persistencia

`TransactionRepository` consulta por fecha de inicio y fin inclusivas. Las pruebas guardan datos dentro y fuera del rango, vacían el contexto de persistencia y verifican los resultados y su orden. La misma suite se ejecuta con H2 y luego con PostgreSQL 16 de Testcontainers.

```powershell
mvn "-Dtest=TransactionRepositoryTest" test
mvn "-Dtest=TransactionRepositoryPostgresIT" test
```

La segunda ejecución abre un PostgreSQL temporal y Spring usa sus credenciales dinámicas. El comando requiere Docker iniciado.

## C. Contrato de autorización de pagos

`orders-ui` consume `POST /payments/authorize` de `payments-api`. La solicitud incluye `orderId`, `amountInCents` y `currency`. El caso de aprobación espera HTTP 200 con `authorizationId` y estado `APPROVED`. Pact prueba el cliente HTTP y genera `target/pacts/orders-ui-payments-api.json` para que el proveedor pueda verificarlo en su propia suite. WireMock comprueba cómo reacciona el cliente cuando el proveedor devuelve HTTP 503.

```powershell
mvn "-Dtest=PaymentsPactTest,PaymentsWireMockTest" test
```

Para correr A, H2 y C juntos, usa `mvn clean test`. Ejecuta PostgreSQL y PIT por separado con los comandos anteriores. Los resultados de JUnit quedan en `target/surefire-reports`.
