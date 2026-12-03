# Especificação do projeto - Lanterna Mágica

Disciplina: Desenvolvimento Web e Mobile
Professor: Wesley Massardi
Aluno: Leonardo

## 1. Sobre o projeto

O Lanterna Mágica é um app Android para guardar uma lista de filmes e séries. Nele dá para anotar o que eu quero assistir, marcar o que já assisti e dar uma nota para cada título.

O projeto foi feito a partir do Acervo (o catálogo de livros da apostila). A estrutura é a mesma: lista com RecyclerView, adapter personalizado, interface para os cliques, banco SQLite e padrão DAO. Mudei o tema para filmes e séries e acrescentei filtro, nota em estrelas, tipo (filme ou série), pôster e um banner com o pôster no formulário.

- Plataforma: Android 8.0 (API 26) ou superior
- Linguagem: Kotlin, com as telas em XML
- Banco de dados: SQLite, salvo no próprio celular

## 2. Requisitos funcionais

| Código | Descrição |
| --- | --- |
| RF01 | Listar os filmes e séries em cartões, em ordem alfabética |
| RF02 | Mostrar no topo quantos títulos tem na lista e quantos já foram assistidos |
| RF03 | Marcar ou desmarcar como assistido direto no cartão |
| RF04 | Filtrar a lista em Todos, Para assistir e Assistidos |
| RF05 | Cadastrar um título com nome, tipo, ano, plataforma, link do pôster, nota e se já assistiu |
| RF06 | Editar um título tocando no cartão (usa o mesmo formulário do cadastro) |
| RF07 | Validar o formulário antes de salvar |
| RF08 | Pedir confirmação antes de remover um título |
| RF09 | Dar nota de 0 a 5 estrelas e escolher entre Filme e Série |
| RF10 | Mostrar o pôster do título; se não tiver pôster ou internet, mostra a inicial do nome |
| RF11 | Mostrar no topo do formulário um banner com o pôster, que atualiza enquanto o nome e o link são digitados |

Os requisitos RF04, RF09, RF10 e RF11 não existem no Acervo, são as funcionalidades que eu acrescentei.

## 3. Requisitos não funcionais

| Código | Descrição |
| --- | --- |
| RNF01 | Os dados ficam salvos no celular e continuam lá depois de fechar o app |
| RNF02 | O app funciona sem internet, só os pôsteres precisam de conexão |
| RNF03 | Funciona a partir do Android 8.0 (API 26) |
| RNF04 | Visual preto e amarelo usando os componentes do Material Design 3 |
| RNF05 | As consultas usam argumentos com `?` no WHERE para evitar SQL injection |

## 4. Telas

![Telas do app](telas.png)

### 4.1 Lista (MainActivity)

Tela inicial do app. Em cima fica o nome do app e o resumo ("Na lista: 10 · Assistidos: 5"). Embaixo vêm os filtros e os cartões.

Cada cartão mostra o pôster, o nome, o tipo e o ano, a nota em estrelas, a plataforma, a caixa "Assistido" e o botão de excluir.

- Tocar no cartão abre a edição daquele título
- Marcar "Assistido" já salva no banco e atualiza o resumo
- O botão + abre o cadastro
- Se a lista estiver vazia aparece a mensagem "Nada por aqui ainda"

### 4.2 Filtro

São três opções em cima da lista: Todos, Para assistir e Assistidos. O filtro muda só os cartões que aparecem. O resumo do topo continua contando a lista inteira.

### 4.3 Cadastro (FormFilmeActivity)

Abre pelo botão + com o título "Novo título".

No topo da tela fica um banner. Enquanto não tem pôster, ele mostra um quadrado amarelo com a inicial do nome que está sendo digitado. Quando um link de pôster é colado, a capa aparece na frente e a mesma imagem aparece ampliada e escurecida no fundo do banner.

Os campos são: nome, tipo (Filme ou Série), ano, plataforma, link do pôster, nota e "Já assisti". Plataforma e pôster são opcionais. Se a plataforma ficar em branco, o app salva "Não informada".

### 4.4 Edição

É a mesma tela do cadastro, mas aberta tocando em um cartão. O título muda para "Editar título", o banner já abre com o pôster e o nome do filme, e os campos já vêm preenchidos com o que está no banco. Ao salvar, o registro é atualizado em vez de criar outro.

### 4.5 Validação

Se algum campo estiver errado, ele fica vermelho com a mensagem embaixo e nada é salvo.

| Campo | Regra | Mensagem |
| --- | --- | --- |
| Nome | Obrigatório | Campo obrigatório |
| Ano | Entre 1888 e 2100 | Informe um ano entre 1888 e 2100 |
| Link do pôster | Vazio ou começando com https:// | O link deve começar com https:// |

Usei 1888 porque é o ano do filme mais antigo conhecido. O https:// é obrigatório porque o Android bloqueia links http:// por padrão.

### 4.6 Exclusão

O botão de lixeira abre a pergunta "Remover da lista?" com o nome do título. Cancelar fecha a caixa e Remover apaga do banco e mostra o aviso "Removido da lista".

## 5. Banco de dados

O banco se chama `lanterna.db` e tem uma tabela, `filmes`. Cada linha da tabela vira um objeto da data class `Filme`.

| Coluna | Tipo | Campo na classe Filme | Observação |
| --- | --- | --- | --- |
| id | INTEGER | id: Long | Chave primária com AUTOINCREMENT |
| titulo | TEXT | titulo: String | Obrigatório |
| tipo | TEXT | tipo: String | "Filme" ou "Série" |
| ano | INTEGER | ano: Int | Entre 1888 e 2100 |
| plataforma | TEXT | plataforma: String | "Não informada" quando vazio |
| nota | INTEGER | nota: Int | De 0 a 5 |
| assistido | INTEGER | assistido: Boolean | 0 ou 1, porque o SQLite não tem booleano |
| poster_url | TEXT | posterUrl: String | Link do pôster ou vazio |

Na primeira vez que o app abre, o banco já é criado com 10 títulos de exemplo: Cidade de Deus, Interestelar, Dark, Central do Brasil, Breaking Bad, O Auto da Compadecida, Parasita, A Viagem de Chihiro, Stranger Things e Duna.

O banco está na versão 2. A versão mudou quando entrou a coluna do pôster. O `onUpgrade` apaga a tabela e cria de novo, que é a forma usada na apostila.

## 6. Organização do código

| Pacote | Classes | O que faz |
| --- | --- | --- |
| model | Filme | Data class com os dados de um título |
| data | BancoHelper | Cria e atualiza o banco |
| data | FilmeDao | Interface com as operações (listar, buscar, inserir, atualizar, excluir) |
| data | FilmeDaoSQLite | Implementa o FilmeDao. Todo o SQL do app fica aqui |
| ui | FilmeAdapter | Monta os cartões da lista |
| ui | FilmeListener | Interface que o adapter usa para avisar a tela dos cliques |
| raiz | MainActivity | Tela da lista |
| raiz | FormFilmeActivity | Tela de cadastro e edição |

As telas não têm SQL nenhum. Elas usam a interface `FilmeDao` e só o `FilmeDaoSQLite` sabe como o banco funciona. Assim, se um dia o banco mudar (por exemplo, para o Room), só é preciso criar outra classe que implemente o `FilmeDao`.

Caminho de um clique no cartão: adapter → FilmeListener → Activity → FilmeDao → banco.

## 7. Bibliotecas usadas

- Material Components (cartões, botões, campos de texto, chips do filtro e caixa de confirmação)
- RecyclerView
- Coil, para carregar os pôsteres a partir do link

Os pôsteres dos títulos de exemplo são do The Movie Database (TMDB). O app usa só o link público das imagens, sem acessar a API.
