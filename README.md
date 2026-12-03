# Lanterna Mágica

App Android para montar sua lista de filmes e séries: o que você quer assistir, o que já assistiu e a nota que deu para cada um.

Projeto da disciplina **Desenvolvimento Web e Mobile**, do professor Wesley Massardi. É baseado no projeto **Acervo** (catálogo de livros) e aplica os mesmos conceitos (RecyclerView, adapter personalizado, interface, SQLite e padrão DAO) em um app com tema próprio e funcionalidades novas.

A especificação completa, com os requisitos e as telas, está em [docs/ESPECIFICACAO.md](docs/ESPECIFICACAO.md).

## Funcionalidades

- Lista de filmes e séries em cartões, em ordem alfabética, com pôster, tipo, ano, nota em estrelas e plataforma
- Resumo no topo: total na lista e quantos já foram assistidos
- Marcar como assistido direto no cartão
- **Filtro**: Todos, Para assistir e Assistidos
- Banner com o pôster no topo do formulário, que atualiza enquanto você digita
- Cadastro e edição no mesmo formulário, com validação (título obrigatório, ano entre 1888 e 2100, link do pôster com `https://`)
- Confirmação antes de remover
- Tudo salvo no próprio celular com SQLite: fechar o app não apaga nada
- 10 títulos de exemplo já cadastrados

## Estrutura

| Pacote | Classes | Responsabilidade |
|---|---|---|
| `model` | `Filme` | Data class com os dados de um título |
| `data` | `BancoHelper`, `FilmeDao`, `FilmeDaoSQLite` | Banco SQLite e todo o acesso aos dados (padrão DAO) |
| `ui` | `FilmeAdapter`, `FilmeListener` | Adapter da lista e interface que avisa a tela sobre os cliques |
| raiz | `MainActivity`, `FormFilmeActivity` | Tela da lista e tela de cadastro/edição |

## Tecnologias

- Kotlin + Views (XML) + Material Design 3
- RecyclerView com adapter personalizado
- SQLite com `SQLiteOpenHelper` e padrão DAO
- [Coil](https://coil-kt.github.io/coil/) para carregar os pôsteres

## Como rodar

1. No Android Studio: **File → New → Project from Version Control** e cole o link deste repositório
2. Espere o Gradle Sync terminar
3. Rode em um emulador ou celular com Android 8.0 (API 26) ou superior

## Créditos

Pôsteres dos títulos de exemplo: [The Movie Database (TMDB)](https://www.themoviedb.org/). O app usa apenas os links públicos das imagens, sem acessar a API.
