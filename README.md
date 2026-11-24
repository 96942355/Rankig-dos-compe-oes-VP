# Ranking dos Campeões

Aplicativo Android de gestão local de notas e pontuação da Madeireira Campeão da Construção, em Brasília-DF.

## Estado atual

- O app Android é uma `Activity` com uma interface HTML/CSS/JavaScript local em `app/src/main/assets/index.html`, exibida por `WebView`.
- Para conferir no navegador a tela inicial Android usada pelo APK, abra `app/src/main/assets/index.html?app=1`; o preview não tem acesso ao banco Room nem à ponte nativa.
- `AndroidAppBridge.kt` conecta a interface às operações Kotlin e ao banco Room.
- Notas, colaboradores, pontuação e auditoria ficam no aparelho. Não há sincronização de ranking entre aparelhos nem reivindicação de ordem via Firestore.
- No Android, o scanner envia a imagem à integração Firebase AI, calcula uma prévia e salva a nota como pendente; somente após a conferência e aprovação do ADM os pontos entram no ranking. O ADM pode abrir o anexo, corrigir os dados/erros da nota e registrar ajustes positivos ou negativos de pontos com justificativa. A leitura requer configuração Firebase válida e conectividade.
- A tela de acesso mantém apenas a matrícula/usuário neste aparelho, nunca a senha; as senhas são limitadas a 8 caracteres. Para a instalação de demonstração, o acesso ADM é `ADM-001` / `Campeao8`; substitua essa credencial antes de usar em produção.
- O painel ADM destaca primeiro o desempenho da equipe; ao expandir um funcionário, mostra a evolução mensal de pontos, notas aprovadas e volume. Configurações é dedicada às contas administrativas, cujas senhas são armazenadas em hash. Na tela Equipe, o ADM gerencia funcionários, cadastra notas manualmente e revisa anexos antes de aprovar pontos; Relatórios oferece um atalho para essa fila. Contas de operadores continuam ligadas ao cadastro de funcionários.
- Há também um protótipo web em `web-prototipo/`; ele não substitui nem configura o backend do app Android.

## Requisitos para desenvolvimento

- Android Studio com JDK 17
- Android SDK 36
- Dispositivo ou emulador Android API 24+
- Projeto Firebase real e correspondente ao `applicationId` para testar os recursos Firebase

No Windows, abra o projeto no Android Studio, aguarde a sincronização do Gradle e execute a configuração `app`. O wrapper deste repositório usa Gradle 8.10.2. Para compilar pela linha de comando, use `gradlew.bat` depois de instalar/configurar o JDK 17.

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

O APK de depuração é gerado como `app/build/outputs/apk/debug/RANKINFILNA.apk`; o APK de release, como `app/build/outputs/apk/release/RANKINFILNA.apk`. A versão debug serve para testes, não para publicação.

## Arquitetura

```text
app/src/main/
├── assets/                 # Interface local HTML/CSS/JavaScript e fontes
├── java/.../AndroidAppBridge.kt
│                           # Ponte entre WebView e código Android
├── java/.../ai/            # Leitura de notas com Firebase AI
├── java/.../data/          # Room, DAOs e repositório local
├── java/.../model/         # Entidades e cálculo de pontuação
├── java/.../security/      # Sessão local, hash de senha e integridade de imagem
└── java/.../export/        # Exportação de relatórios
```

## Testes

```powershell
.\gradlew.bat testDebugUnitTest
```

Os testes locais não substituem a validação em aparelhos reais. Teste login, captura e seleção de imagem, análise OCR, revisão pelo ADM, relatórios, exportação, rotação e migração de dados antes de disponibilizar o app.

## Antes de colocar em produção

1. Substituir a configuração Firebase de exemplo por uma configuração do projeto real, revisar as restrições de API e habilitar os serviços necessários.
2. Definir contas e senhas individuais, remover credenciais e colaboradores de demonstração e validar as permissões administrativas.
3. Decidir e implementar autenticação de servidor e sincronização segura caso ranking compartilhado ou resgate de ordem sejam necessários. A autenticação atual é local e não comprova identidade perante um backend.
4. Configurar assinatura release própria e protegida; o build release atual está ligado à chave debug e não deve ser publicado.
5. Validar pontuação, OCR, termos/privacidade para envio de imagens a um serviço de IA, regras de retenção e consentimento dos colaboradores.
6. Fazer QA de acessibilidade, aparelhos/tamanhos de tela, perda de rede, restauração/backup e atualização sem perda de dados.
7. Gerar um AAB release assinado e testar a versão assinada no canal interno do Google Play antes da distribuição.

O agente de captura de impressora e o fluxo remoto de reivindicação de ordens não fazem parte do aplicativo implementado neste repositório.
