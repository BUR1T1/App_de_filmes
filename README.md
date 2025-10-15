
# App_de_Filmes

Aplicativo Android desenvolvido com Jetpack Compose que simula um catálogo de filmes no estilo Netflix. O app permite ao usuário buscar, adicionar, editar e excluir filmes com imagens personalizadas da galeria. Os dados são armazenados temporariamente em memória, sem persistência entre sessões.

## Funcionalidades

- Busca de filmes por título com filtro dinâmico
- Adição de novos filmes com:
  - Título
  - Ano
  - Imagem selecionada da galeria do dispositivo
- Edição de título de filmes existentes
- Exclusão de filmes da lista
- Exibição visual estilo catálogo Netflix:
  - Imagem de fundo adaptável ao card
  - Título sobreposto com gradiente escuro para legibilidade

## Tecnologias utilizadas

- Kotlin
- Jetpack Compose
- Coil (para carregamento de imagens via URI)
- Activity Result API (para seleção de imagens da galeria)

## Permissões

O app solicita permissão de leitura da galeria para permitir que o usuário selecione imagens personalizadas para os filmes.

```xml
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
