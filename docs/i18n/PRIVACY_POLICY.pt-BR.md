# Política de Privacidade — AmpForge

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contato:** `maanindersinghsidhu@gmail.com`  
**ID do Aplicativo:** `com.northfield.ampforge`

---

## 1. Arquitetura de Privacidade Local-First

O AmpForge foi projetado como um companheiro de engenharia elétrica **local-first** (prioridade local) para cálculos de preenchimento de eletrodutos e queda de tensão de alimentadores NEC 2023 e NEC 2026:

- **Zero Conta Obrigatória:** Todas as calculadoras principais, predefinições personalizadas de cabos, exportações CSV/levantamentos e arquivos de banco de dados Room funcionam localmente no seu dispositivo sem criar uma conta.
- **Sem Anúncios Comportamentais ou Rastreadores:** O AmpForge contém zero SDKs de publicidade, zero redes de anúncios de terceiros e zero rastreamento entre aplicativos.
- **Zero Permissões Sensíveis em Tempo de Execução:** O AmpForge não solicita localização, contatos, microfone, registro de chamadas ou sensores contínuos em segundo plano.

---

## 2. Recursos Opcionais e Processamento de Dados

### A. Sincronização Opcional em Nuvem para Equipes (Google Sign-In e Cloud Firestore)
Se você optar por entrar via **Configurações e Sincronização em Nuvem**:
- A autenticação usa **Google Credential Manager** e **Firebase Authentication** (espaço de trabalho Identity Platform isolado por locatário `ampforge-xeet9`).
- Seus trabalhos de eletroduto, percursos de alimentadores e predefinições explicitamente sincronizados são armazenados em seu caminho de usuário privado dentro do Cloud Firestore (banco de dados `ampforge`).
- **Exclusão no Aplicativo:** Você pode excluir permanentemente seus documentos em nuvem sincronizados e sua conta do Firebase Auth a qualquer momento usando **Excluir Conta na Nuvem e Dados Sincronizados** nas Configurações. Os arquivos locais do banco de dados Room neste dispositivo são preservados, a menos que você desinstale o aplicativo ou limpe o armazenamento do aplicativo.

### B. Extrator Opcional de Quadros e Especificações por IA (Firebase AI Logic)
Quando você toca em **Extrair e Auditar NEC 2026**:
- Apenas o texto do cronograma do painel e a imagem opcional da folha de estimador anexada explicitamente são transmitidos para o **Firebase AI Logic** (`gemini-2.5-flash`) para analisar bitolas de cabos, tamanhos de eletrodutos e notas de derating NEC.
- Se estiver offline ou não configurado, o AmpForge recorre imediatamente a um analisador determinista local no dispositivo sem chamadas de rede.

### C. Faturamento do Google Play
Assinaturas no aplicativo (`ampforge_pro_monthly`, `ampforge_pro_yearly`) e desbloqueios vitalícios (`ampforge_pro_lifetime`) são processados exclusivamente pelo **Google Play**. A Northfield Software LTD nunca recebe ou armazena os detalhes do seu cartão de pagamento ou conta bancária.

---

## 3. Retenção de Dados e Contato

Os registros de obras locais permanecem no seu dispositivo sob seu controle. Os registros de sincronização em nuvem permanecem até que você os exclua nas Configurações ou entre em contato com `maanindersinghsidhu@gmail.com` para suporte.