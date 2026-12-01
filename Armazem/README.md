# Projeto Armazém

Sistema de gestão de armazém em Java com interface gráfica JavaFX.
Disciplina: Programação 2 — Centro Universitário do Estado do Pará (Engenharia de Computação).

Há dois perfis de usuário:
- **Gerente do Armazém:** cadastra o armazém e os produtos (alimentos, bebidas e eletrônicos), edita, remove, reabastece e vê os alertas de estoque baixo e de produtos vencidos.
- **Cliente:** escolhe um armazém, monta o pedido, vê o total e o tempo estimado de espera e finaliza a compra (o estoque é atualizado).

## Equipe
- Alexandre Conde
- Gabriel Castro
- Guilherme Magno

## Requisitos
- **JDK 17 ou superior** (testado com o JDK 24). Para conferir, digite `java -version` no terminal.
- **Apache Maven 3.8 ou superior.** Para conferir, digite `mvn -version`.
  - Download: https://maven.apache.org/download.cgi (no Windows, extraia para `C:\maven` e adicione `C:\maven\bin` à variável de ambiente `Path`; depois feche e abra o terminal).
- Conexão com a internet na primeira execução (o Maven baixa o JavaFX automaticamente).

## Como executar

### Pelo terminal (recomendado)
1. Abra um terminal **dentro da pasta do projeto** (a pasta que contém o arquivo `pom.xml`).
2. Execute:
   ```
   mvn javafx:run
   ```
3. Na primeira vez o Maven demora alguns minutos baixando as dependências. Depois, a janela de login abre.

### Pelo VS Code
1. Instale a extensão **Extension Pack for Java**.
2. Use *File → Open Folder* e abra a pasta que contém o `pom.xml`.
3. Abra o terminal (*Terminal → New Terminal*) e execute `mvn javafx:run`.

### Por outra IDE (IntelliJ, NetBeans, Eclipse)
Abra a pasta como **projeto Maven**, aguarde o download das dependências e execute a classe `app.Launcher`.
(Não execute `app.Main` diretamente: pode aparecer o erro "JavaFX runtime components are missing".)

## Como usar
1. Na aba **Cadastrar**, crie um usuário **Gerente do Armazém** e outro **Cliente**
   (nome com no mínimo 3 caracteres, e-mail com `@`, senha com no mínimo 6 caracteres).
2. Entre como Gerente, cadastre o armazém (nome, endereço e capacidade em kg) e os produtos.
3. Saia, entre como Cliente, escolha o armazém, adicione produtos ao pedido e finalize.

## Persistência dos dados
Os dados (usuários, armazéns, produtos e pedidos) são gravados no arquivo `dados_armazem.dat`,
criado na pasta de onde o sistema foi executado, e recarregados automaticamente ao abrir.
Para começar do zero, feche o sistema e apague esse arquivo.

## Estrutura do projeto
```
pom.xml
docs/diagrama_uml_armazem.pdf   Diagrama UML de classes
src/main/java/
  model/        Regras de negócio (não depende de JavaFX)
  controller/   Telas JavaFX e tratamento de eventos
  app/          Inicialização (Main e Launcher)
  teste/        Testes simples de console para o modelo
src/main/resources/estilo.css   Tema visual (cores, botões, tabelas)
```

## Problemas comuns
- **`mvn` não é reconhecido:** o Maven não está instalado ou o `C:\maven\bin` não está no `Path`. Feche e abra o terminal depois de configurar.
- **"Could not find a pom.xml":** o terminal não está na pasta certa. Entre na pasta que contém o `pom.xml`.
- **Erro de versão do Java:** use o JDK 17 ou superior.

## Login dos Gerentes de armazém e clientes existem
  Aqui estão os login de acesso dos gerentes e armazéns criados, caso queira inspecionar algo.
1- Alessandra, ale@gmail.com, 131313
2- Pedro Girotto, girotto@gmail.com, 121212
  Foi criado também um cliente pra servir como exemplo.
1- Abner, abner@gmail.com, 111111
