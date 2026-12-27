# AmpForge (`com.northfield.ampforge`)

**AmpForge** é um companheiro de eletricidade profissional offline projetado especificamente para eletricistas comerciais, estimadores e inspetores. Construído estritamente de acordo com os padrões do **Código Elétrico Nacional (NEC 2023 & 2026)**, o AmpForge elimina tabelas de consulta trabalhosas e poluição de teclado com uma interface de projeto industrial de alto contraste e uma tela interativa de compactação de eletroduto de seção transversal.

---

## 🌟 Principais Recursos

1. **Motor Determinístico NEC Capítulo 9**: Cálculo exato de porcentagens de preenchimento de seção transversal de condutores mistos (40% para 3+ cabos, 31% para 2 cabos, 53% para 1 cabo) referenciando Tabela 1, Tabela 4, Tabela 5, Tabela 8 e Anexo C.
2. **Alerta de Perigo de Taxa de Empastamento ao Vivo**: Detecção imediata e sinalização de taxas de empastamento em eletrodutos ($D/d$ entre 2.8 e 3.2).
3. **Derating Ambiental e de Agrupamento**: Calculadora de fatores de correção de temperatura e agrupamento por NEC Tabela 310.15.
4. **Calculadora de Queda de Tensão de Alimentadores de Precisão**: Computação de queda de tensão CA/CC monofásica e trifásica utilizando parâmetros exatos de impedância da Tabela 9 do Capítulo 9 ($R\cos\theta + X\sin\theta$) para condutores de Cobre e Alumínio em eletrodutos de PVC, EMT e aço rígido.
5. **Tela Interativa de Embalagem de Eletroduto (`Canvas`)**: Renderização em escala da seção transversal de círculos de condutores THHN/XHHW dentro das paredes do eletroduto.
6. **Superpoderes Nativos do Android**: Bloco de Configurações Rápidas para verificações de preenchimento de eletroduto com um toque e Widget de Tela Inicial Glance exibindo o status do eletroduto fixado.
7. **Monetização de Dois Níveis e Privacidade**:
   - **Nível Gratuito**: 100% funcional offline, sem barreiras de login, sem anúncios, calculadoras completas de eletroduto e queda de tensão.
   - **Pro Tier**: Extração de cronograma de painel com Firebase AI Logic, submissões em PDF para clientes/inspetores e sincronização segura em nuvem Cloud Firestore multi-dispositivo.

---

## 📋 Resumo da Cobertura NEC

| Seção / Tabela NEC | Escopo e Norma de Engenharia |
|--------------------|--------------------------------|
| **Capítulo 9 Tabela 1** | Porcentagem máxima da seção transversal de eletroduto e tubulação para preenchimento com condutores (1 cabo 53%, 2 cabos 31%, 3+ cabos 40%). |
| **Capítulo 9 Tabela 4** | Dimensões e porcentagem de preenchimento para eletrodutos EMT, IMC, RMC e PVC. |
| **Capítulo 9 Tabela 5** | Dimensões de condutores isolados e fios de luminária (THHN, THWN-2, XHHW-2). |
| **Capítulo 9 Tabela 8** | Propriedades dos condutores (resistência CC a 75°C para cobre e alumínio nu e revestido). |
| **Capítulo 9 Tabela 9** | Resistência CA e reatância para cabos de 600V em eletrodutos. |
| **Tabela 310.15(C)(1)** | Fatores de ajuste para mais de três condutores portadores de corrente em um eletroduto ou cabo. |

---

## 🛠️ Comandos de Construção e Contribuição

O AmpForge é construído com **Kotlin, Jetpack Compose, Material 3 e Room**, visando `compileSdk 35` e `minSdk 26`.

- **Executar Testes Unitários JVM e Robolectric**:
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Montar APK de Depuração FOSS**:
  ```bash
  ./gradlew assembleFossDebug
  ```
- **Montar AAB de Versão Google Play**:
  ```bash
  ./gradlew bundlePlayRelease
  ```

---

## 🔒 Garantia de Privacidade

O AmpForge requer **zero permissões confidenciais de tempo de execução**. Todos os cálculos locais de eletroduto e planilhas do banco de dados Room permanecem estritamente no dispositivo. O backup em nuvem e os recursos de IA do Firebase são estritamente opcionais nas Configurações.

---

## 📄 Licença

Licenciado sob a **Licença Apache 2.0**. Copyright © 2026 Northfield Software LTD. Consulte [LICENSE](file:///D:/App_Factory/apps/ampforge/LICENSE) para obter detalhes.