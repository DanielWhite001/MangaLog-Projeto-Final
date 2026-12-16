# MangáLog

**Daniel Fontes de Jesus Freitas · Turma G101662**
Projeto final de Android · Java, XML e SQLite

O MangáLog é uma estante pessoal de mangás. Cada review reúne o título da obra, uma nota inteira de 1 a 10 e a opinião do leitor. O aplicativo funciona offline e armazena as leituras no próprio dispositivo.

## Telas do aplicativo

O botão **← Voltar para Minhas leituras** fica no topo do formulário durante a rolagem. Ele fecha a tela sem salvar o que foi digitado. Ao editar uma review, a versão anterior permanece na estante.

Capturas do emulador Android API 37 com resenhas de exemplo. Uma instalação nova começa com a estante vazia.

| Minhas leituras | Nova Review |
| :---: | :---: |
| <img src="docs/capturas/estante.png" width="260" alt="Três mangás em ordem alfabética com notas e resumos"> | <img src="docs/capturas/cadastro.png" width="260" alt="Formulário vazio com campos de título, nota e opinião"> |
| **Editar Review** | **Confirmar exclusão** |
| <img src="docs/capturas/edicao.png" width="260" alt="Edição da review de One Piece com nota 10"> | <img src="docs/capturas/exclusao.png" width="260" alt="Diálogo com as opções Cancelar e Excluir"> |

## Como executar

1. Clone o repositório ou extraia o ZIP. No Android Studio, abra a pasta que contém `settings.gradle.kts`.
2. Use o JDK 25 para executar o Gradle e instale a plataforma SDK 37. O código do aplicativo usa Java 11. Os arquivos `.gradle.kts` configuram a compilação.
3. Aguarde a sincronização. O primeiro build precisa de internet para baixar as dependências.
4. Escolha o módulo **app** e um aparelho ou emulador com Android 7.0 (API 24) ou superior. Clique em **Run**.
5. Toque em **+ Nova Review**, preencha os três campos e salve. Para editar ou excluir, toque no cartão da obra.

## Como os dados percorrem o aplicativo

A [MainActivity](app/src/main/java/com/example/projetofinal/MainActivity.java) abre o editor por uma Intent. O valor zero identifica um cadastro novo. Para editar, o [ReviewAdapter](app/src/main/java/com/example/projetofinal/telas/ReviewAdapter.java) informa o ID do cartão selecionado. Assim, duas resenhas com o mesmo título podem ser alteradas separadamente.

A [EditorActivity](app/src/main/java/com/example/projetofinal/telas/EditorActivity.java) envia os campos ao [Validador](app/src/main/java/com/example/projetofinal/modelo/Validador.java). Se algum campo for inválido, a tela exibe a mensagem de `DadosInvalidosException`. Se os dados forem válidos, o [ReviewDAO](app/src/main/java/com/example/projetofinal/dao/ReviewDAO.java) grava o objeto `Review`. Ao voltar à estante, `onResume()` consulta o banco e atualiza os cartões e o contador.

### Banco de dados

[Banco.java](app/src/main/java/com/example/projetofinal/dao/Banco.java) estende `SQLiteOpenHelper` e gerencia a tabela `reviews` do arquivo `mangalog.db`. A versão 2 adiciona um índice por título sem apagar os registros da versão anterior.

| Campo | Tipo | Regra |
| --- | --- | --- |
| `id` | INTEGER | Chave primária gerada automaticamente |
| `titulo` | TEXT | De 1 a 100 caracteres após remover espaços das extremidades |
| `nota` | INTEGER | De 1 a 10, com restrição CHECK no banco |
| `texto` | TEXT | De 1 a 2.000 caracteres após remover espaços das extremidades |

O DAO usa `ContentValues` para gravar e parâmetros `?` para selecionar por ID. A consulta ordena por `titulo COLLATE NOCASE, id DESC`. Em caso de empate, a review mais recente aparece primeiro. A ordenação de títulos acentuados pode diferir da ordem alfabética do português.

## Requisitos e matriz de rastreabilidade

| Requisito | Implementação | Verificação |
| --- | --- | --- |
| RF01 · Cadastrar uma review | EditorActivity, Validador, ReviewDAO | T1, T3 |
| RF02 · Ordenar os cartões e mostrar o total | MainActivity, ReviewAdapter, ReviewDAO | T2, M1 |
| RF03 · Abrir a review selecionada pelo ID | ReviewAdapter, EditorActivity | T2, T3 |
| RF04 · Editar sem alterar outra review | EditorActivity, ReviewDAO | T2, T3 |
| RF05 · Cancelar ou confirmar a exclusão | EditorActivity, ReviewDAO | T3 |
| RF06 · Recusar campos vazios, notas inválidas e textos acima dos limites | Validador, DadosInvalidosException | T1, T3 |
| RF07 · Preservar o rascunho ao recriar a tela e os dados salvos ao reabrir o app | EditorActivity, Banco, ReviewDAO | T2, T3, M2 |

## Testes automatizados

Os nove testes passaram. Os quatro testes de Android rodaram em uma cópia com banco separado no emulador API 37.

| Grupo | Cobertura | Resultado |
| --- | --- | --- |
| T1 · [ValidadorTest](app/src/test/java/com/example/projetofinal/ValidadorTest.java) | Limpeza de espaços, ID, limites de tamanho, títulos, notas e opiniões inválidas | 5 de 5 |
| T2 · [ReviewDAOTest](app/src/androidTest/java/com/example/projetofinal/ReviewDAOTest.java) | Reabertura do banco, apóstrofo no título, ordenação, títulos iguais, edição e exclusão por ID | 1 de 1 |
| T3 · [EditorTest](app/src/androidTest/java/com/example/projetofinal/EditorTest.java) | Retorno à estante sem salvar, rascunho ao recriar a tela e fluxo de cadastro, edição, cancelamento e exclusão com Espresso | 3 de 3 |

### Como repetir

No Android Studio, abra **app → kotlin+java**. Em **(test)**, clique com o botão direito em `ValidadorTest` e escolha **Run**. Em **(androidTest)**, repita com `ReviewDAOTest` e `EditorTest` usando um emulador de teste com a estante vazia.

No PowerShell, a partir da raiz do projeto, execute o primeiro comando para compilar e rodar os testes locais. O segundo requer um emulador ou aparelho de teste conectado.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
```

### Verificações manuais no emulador

- **M1 — Ordem e contador.** Cadastre Sol com nota 8 e depois Lua com nota 9. Confira se aparecem duas reviews, com Lua em primeiro lugar. Altere a nota de Lua para 10 e confira se Sol continua com 8.
- **M2 — Rotação e persistência.** Gire a tela, volte à posição inicial e confira o contador. Force a parada do app nas configurações do Android, sem limpar o armazenamento. Reabra e confira títulos e notas. Na verificação em API 37, Lua e Sol permaneceram com as notas 10 e 8.

## Diário de desenvolvimento

### Por que o cartão aparecia vazio?

Ao abrir o arquivo `item_review.xml` no Android Studio, achei que tinha configurado o cartão errado. Levei alguns minutos para entender o que estava acontecendo. Foi um engano meu. Os três campos de texto estavam vazios porque a prévia ainda não tinha dados de exemplo.

Com o atributo `tools:text`, consegui visualizar o título, a nota e o resumo no editor. Esses exemplos aparecem apenas na prévia do Android Studio e não são gravados no banco. No aplicativo, o `ReviewAdapter` é responsável por preencher os cartões com as resenhas salvas.

### Erro de compilação no AndroidManifest.xml

Ao registrar a `EditorActivity`, removi por engano a tag de abertura da `MainActivity`. O bloco `<intent-filter>` ficou diretamente dentro de `<application>`, e a tag `</activity>` ficou sem a abertura correspondente. O Gradle não conseguiu interpretar o XML e interrompeu a compilação na tarefa `:app:processDebugMainManifest`.

Para corrigir o erro, restaurei a abertura da `MainActivity` antes do `<intent-filter>`. Assim, a ação `MAIN` e a categoria `LAUNCHER` voltaram a ficar dentro da tela que deve abrir ao tocar no ícone do aplicativo. A `EditorActivity` ficou em uma declaração separada, com `android:exported="false"`, pois o próprio app abre o formulário.

Após a [correção no Manifest](https://github.com/DanielWhite001/MangaLog-Projeto-Final/commit/76fdfddff789b24a042bb6aba0dd9187ca859072), a compilação e os testes unitários passaram. A inspeção do APK com a ferramenta `aapt` confirmou que a `MainActivity` estava registrada como tela inicial.
