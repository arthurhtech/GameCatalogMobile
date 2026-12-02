# PlayDex 🎮

Aplicativo Android desenvolvido em **Kotlin** com **Jetpack Compose** para descoberta de jogos digitais e gerenciamento de uma estante pessoal na nuvem.

---

## ✨ Funcionalidades

### 🔎 Aba Explorar (RAWG API)
* **Catálogo em tempo real:** Listagem de jogos consumida diretamente da API pública da RAWG (`GET`).
* **Busca otimizada (Debounce):** Pesquisa por título com atraso de 500 ms para evitar requisições excessivas a cada caractere digitado.
* **Filtros de ordenação:** Alternância rápida entre **Em Alta** (relevância/popularidade) e **Mais bem avaliados** (ranking por nota do Metacritic).
* **Rolagem infinita:** Carregamento automático de novas páginas ao chegar ao final da lista, com tratamento contra itens duplicados.
* **Detalhes e favoritar:** Exibição de metadados (nota RAWG, Metacritic, data de lançamento, gêneros e plataformas) e adição à estante pessoal com bloqueio de duplicatas.

### ⭐ Aba Favoritos — Minha Estante (MockAPI)
* **Persistência em nuvem (CRUD completo):** Integração RESTful utilizando **Retrofit** e **Gson** para listar (`GET`), adicionar (`POST`), editar (`PUT`) e remover (`DELETE`) jogos da estante.
* **Gerenciamento de progresso:** Classificação do jogo entre os status *Quero Jogar*, *Jogando* e *Zerado*.
* **Avaliação e anotações:** Sistema interativo de notas de **0 a 5 estrelas** e campo de texto para observações pessoais.
* **Carregamento de imagens:** Exibição assíncrona das capas com a biblioteca **Coil**.

---

## 🛠️ Tecnologias Utilizadas

* **Linguagem:** Kotlin
* **Interface:** Jetpack Compose (Material 3)
* **Arquitetura:** MVVM (`ViewModel` + `StateFlow`)
* **Rede e Serialização:** Retrofit 2 + Gson
* **Imagens:** Coil
* **APIs:** [RAWG Video Games Database API](https://rawg.io/apidocs) e [MockAPI](https://mockapi.io/)

---

## 🚀 Como Rodar o Projeto

### Pré-requisitos
* **Android Studio** (Ladybug ou superior recomendado)
* **JDK 17** ou superior
* Emulador Android (API 24+) ou dispositivo físico com Depuração USB ativada
* Conexão com a internet (para consulta às APIs e carregamento das capas)

### Passo a passo
1. **Clone o repositório:**
   ```bash
   git clone <URL_DO_REPOSITORIO>
   ```
2. **Abra no Android Studio:**
   * Vá em **File > Open** e selecione a pasta raiz do projeto.
   * Aguarde a sincronização automática do **Gradle** finalizar.
3. **Execute o aplicativo:**
   * Selecione um emulador ou dispositivo físico na barra superior.
   * Clique no botão **Run (`▶`)** ou pressione **`Shift + F10`**.
4. *(Opcional)* **Gerar APK instalável:**
   * No menu superior, acesse **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
   * O arquivo será gerado em `app/build/outputs/apk/debug/app-debug.apk`.