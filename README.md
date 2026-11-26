# Ranking dos Campeões

Aplicativo Android da Madeireira Campeão da Construção para gestão de notas, pontuação e ranking de funcionários.

## Recursos

- Login por matrícula e senha
- Perfis automático de administrador e operador
- Ranking de produtividade
- Scanner com OCR pelo Firebase AI
- Gestão de equipe e observações
- Relatórios, exportação CSV/PDF e auditoria
- Banco local Room e sessão criptografada

## Executar

Requisitos:

- Android Studio
- JDK 17
- Android SDK 36

```powershell
.\gradlew.bat clean assembleDebug
```

O APK é gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## Estrutura

- `app/src/main/assets/`: interface web e recursos visuais
- `app/src/main/java/com/aistudio/santrirank/mcdfbx/`: código Android
- `ai/`: OCR e análise de documentos
- `data/`: banco Room e repositório
- `model/`: entidades e regras de pontuação
- `security/`: autenticação, hash e sessão
- `export/`: geração de relatórios

## Segurança

Senhas usam PBKDF2-HMAC-SHA256. A sessão usa armazenamento criptografado e há bloqueio temporário após tentativas inválidas.

Antes da distribuição, substitua as credenciais de demonstração e configure uma chave de assinatura release própria.
