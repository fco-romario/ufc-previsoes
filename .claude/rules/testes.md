# Regras de testes

- Backend: JUnit 5 + Mockito para services e modelo; `@SpringBootTest` + MockMvc para controllers. Classes de integração terminam em `IT` e rodam no Failsafe.
- Sem rede nos testes: usar JSON da ESPN salvo em `src/test/resources/espn/`.
- Frontend: testes de service com `HttpTestingController`; lógica de cupom e melhores escolhas testada sem DOM.
- Bug corrigido = teste que reproduz o bug.
