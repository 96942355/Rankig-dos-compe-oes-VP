# Ranking dos Campeões

Aplicativo Android nativo para a **Madeireira Campeão da Construção (Brasília-DF)** - Sistema de ranking e gestão de desempenho de colaboradores através de notas Santri.

## 📱 Visão Geral

O **Ranking dos Campeões** é um aplicativo profissional desenvolvido em **Kotlin + Jetpack Compose** que permite:

- **Ranking em tempo real** de colaboradores por pontuação, volume e notas
- **Scanner OCR com IA (Gemini)** para digitalização automática de notas fiscais
- **Gestão de equipe e notas** operacionais
- **Relatórios gerenciais exclusivos para ADM** com gráficos comparativos multi-série
- **Importação CSV** flexível com deduplicação
- **Exportação CSV/PDF** de relatórios auditados

## 🏗️ Arquitetura

```
com.aistudio.rankingdoscampeoes.mcdfbx/
├── data/           # Room Database, DAOs, Repository
├── model/          # Entidades, Enums, Calculadora de Pontuação
├── ai/             # Serviço OCR com Firebase Vertex AI (Gemini)
├── ui/             # ViewModels, Telas, Navegação, Tema
├── security/       # Autenticação, Sessão ADM/Operador
├── export/         # Exportação CSV/PDF
└── MainActivity.kt # Entry point
```

### Padrões Utilizados
- **Clean Architecture** com separação clara de camadas
- **MVVM** com StateFlow para estado reativo
- **Repository Pattern** para abstração de dados
- **Hilt** para injeção de dependência
- **Navigation Compose** para navegação type-safe
- **Room** com TypeConverters para persistência local

## 🎨 Design System

### Cores (Campeão da Construção)
- **Verde Primário**: `#15803D` / `#166534` (Dark)
- **Âmbar Secundário**: `#B45309` / `#D97706`
- **Dourado Terciário**: `#CA8A04`
- **Superfície**: `#F7F8FA`
- **Cartão**: `#FFFFFF`
- **Borda**: `#E6E8EC`
- **Texto Primário**: `#111827`
- **Texto Secundário**: `#6B7280`

### Tipografia
- **Família**: Plus Jakarta Sans / Inter (system fallback)
- **Pesos**: Regular (400), Medium (500), SemiBold (600), Bold (700)

### Shapes
- Small: 8dp
- Medium: 12dp
- Large: 16dp
- XL: 24dp
- XXL: 32dp

## 📊 Modelo de Pontuação (Centralizado)

```kotlin
object SantriScoreCalculator {
    fun calculate(
        qtdItens: Int,
        qtdUnidades: Double,
        volumeM3: Double,
        areaM2: Double,
        metrosLineares: Double,
        qtdSacos: Double,
        weights: ScoringWeights,
        qtdErros: Int = 0
    ): ScoreBreakdown
    
    fun buildRanking(
        colaboradores: List<Colaborador>,
        notas: List<NotaSantri>,
        weights: ScoringWeights
    ): List<RankingEntry>
}
```

**Critérios de Ordenação do Ranking:**
1. Maior pontuação total
2. Maior volume (m³)
3. Mais notas
4. Mais itens

**Tiers:**
- **Mestre**: ≥ 5.000 pts
- **Ouro**: ≥ 3.000 pts
- **Prata**: ≥ 1.500 pts
- **Bronze**: < 1.500 pts

## 🔐 Autenticação e Permissões

| Perfil | Acesso | Telas |
|--------|--------|-------|
| **ADMIN** | Completo | Ranking, Scanner, Equipe, **Relatórios** |
| **OPERADOR** | Restrito | Ranking, Scanner, Equipe |

- Login com matrícula/código + senha
- PIN do gerente para funções administrativas
- Sessão persistente com DataStore

## 🤖 OCR com Gemini (Firebase Vertex AI)

```kotlin
class SantriAiOcrService {
    suspend fun scanDocument(imageUri: Uri): Result<OcrScanResult>
}
```

**Campos extraídos:**
- Número da nota/pedido/romaneio
- Data de emissão
- Quantidade de itens/SKUs
- Quantidade de unidades
- Volume (m³), Área (m²), Metros lineares
- Quantidade de sacos/embalagens
- Texto bruto para auditoria

## 📦 Dependências Principais

| Biblioteca | Versão |
|------------|--------|
| AGP | 9.1.1 |
| Kotlin | 2.2.10 |
| Compose BOM | 2024.09.00 |
| Navigation Compose | 2.8.9 |
| Room | 2.7.0 |
| KSP | 2.2.10-2.0.2 |
| Hilt | 2.52 |
| Firebase BOM | 34.17.0 |
| Coil | 2.7.0 |
| CameraX | 1.5.0 |
| Accompanist | 0.37.3 |

## 🚀 Build e Execução

### Pré-requisitos
- Android Studio Koala | 2024.1.1+
- JDK 17
- Android SDK 36
- Dispositivo/Emulador API 24+

### Compilar
```bash
./gradlew assembleDebug
```

### APK Gerado
```
app/build/outputs/apk/debug/app-debug.apk
```

### Testes
```bash
./gradlew test          # Unit tests
./gradlew connectedAndroidTest  # Instrumented tests
```

## 📁 Estrutura de Pastas

```
ranking-dos-campeoes/
├── app/
│   ├── src/main/
│   │   ├── java/com/aistudio/rankingdoscampeoes/mcdfbx/
│   │   │   ├── data/
│   │   │   ├── model/
│   │   │   ├── ai/
│   │   │   ├── ui/
│   │   │   ├── security/
│   │   │   ├── export/
│   │   │   ├── RankingDosCampeoesApplication.kt
│   │   │   └── MainActivity.kt
│   │   ├── res/
│   │   │   ├── values/ (strings, colors, themes)
│   │   │   ├── drawable/ (icons, adaptive icons)
│   │   │   ├── mipmap-* (launcher icons)
│   │   │   └── xml/ (backup, file provider)
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── gradle/
│   └── libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## 🔧 Configuração Gradle

### gradle.properties
```properties
android.disallowKotlinSourceSets=false
googleServices.missing.passthrough=true
org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8
kotlin.compiler.execution.strategy=in-process
android.nonTransitiveRClass=true
android.enableArtifactTransforms=false
```

### KSP Config
```kotlin
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
    arg("room.expandProjection", "true")
}
```

## 📋 Funcionalidades por Tela

### 🏠 LoginScreen
- Card de identidade visual (Campeão da Construção • Brasília-DF)
- Seletor de perfil: Operador / Administrador (ADM)
- Campos: Matrícula/E-mail + Senha
- Botão de entrada contextual

### 🏆 RankingScreen
- Título + subtítulo da unidade
- Seletor de período: Hoje / Semana / Mês
- **Pódio Top 3** com cards diferenciados:
  - 1º: Dourado com coroa
  - 2º: Prata (verde)
  - 3º: Bronze
- Lista de perfis com posição, avatar, nome, cargo, pontuação
- Modal de detalhes ao tocar (tier, setor, volume, progresso)

### 📷 ScanScreen
- Seletor de funcionário
- **Tirar Foto** (CameraX) / **Anexar Foto** (Galeria)
- Preview da foto capturada/anexada
- Campo de observação
- **OCR com Gemini** - extrai dados automaticamente
- Preview dos campos extraídos
- Botão "Confirmar Pontos" - salva no Room e atualiza ranking

### 👥 TeamAndNotesScreen
- **Aba Equipe**: Lista de colaboradores (nome, cargo, tier) + detalhes
- **Aba Notas**: Campo rápido para observação + lista cronológica

### 📊 ReportScreen (EXCLUSIVO ADM)
- Verificação de permissão ADM
- Seletor de janela: Jan-Jun / Últ. 3M
- Chips de setor: Geral, Pátio & Corte, Expedição, Balcão Brasília
- **3 KPIs**: Pts Auditados, Volume Total, Eficiência OCR
- **Gráfico multi-série** interativo (Volume, Meta Pts, Entregas)
- Legenda com toggles para mostrar/ocultar séries
- Resumo de auditoria por colaborador com ações:
  - Aprovar/Revisar status
  - Conceder bônus (+50 pts)
- Controle de meta semanal do gerente (±200 pts)
- Botões: Exportar CSV / Exportar PDF

## 📥 Importação CSV

- Suporta delimitadores `;` ou `,`
- Headers flexíveis em português
- Parse tolerante (linhas inválidas puladas com log)
- Transação Room para inserção em lote
- Deduplicação por número da nota

## 📤 Exportação

### CSV
- Cabeçalho com info da empresa e filtros
- Resumo geral (KPIs)
- Ranking por colaborador
- Detalhe completo das notas

### PDF
- Documento formatado com Android PDFDocument
- Mesmos dados do CSV em layout paginado

## ✅ Critérios de Qualidade

- ✅ Compila sem erros: `./gradlew assembleDebug`
- ✅ Sem warnings críticos
- ✅ Room com `exportSchema=true`
- ✅ Sem memory leaks (bitmaps reciclados)
- ✅ Sem side effects em combine transform
- ✅ Try/catch adequado em IO e OCR
- ✅ Loading states em todas as telas
- ✅ Confirmação antes de ações destrutivas
- ✅ Material 3 com tema personalizado
- ✅ Navegação type-safe
- ✅ Hilt para DI
- ✅ Testes unitários e instrumentados

## 📄 Licença

Proprietário - Madeireira Campeão da Construção • Brasília-DF

---

**Desenvolvido com ❤️ para a equipe Campeão da Construção**