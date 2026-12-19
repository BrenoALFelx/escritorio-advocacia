# Escritório de Advocacia

Sistema em Java para um escritório de advocacia controlar processos, clientes, audiências e despesas. Projeto final da disciplina de Programação Orientada a Objetos do curso de Engenharia de Computação da UFCIRJ (antigo CEFET/RJ), em Petrópolis.

Foi feito em **Java puro**, com telas em Swing e sem nenhuma biblioteca externa.

![Tela de processos](docs/processos.png)

## O que o sistema faz

- Cadastra tribunais, pessoas físicas, pessoas jurídicas e advogados.
- Registra processos, com cliente, parte contrária, tribunal e fase.
- Lança audiências, custas e honorários em cada processo.
- Mostra o histórico completo do processo, com o total gasto.
- Salva tudo em um arquivo e recupera ao abrir de novo.

![Histórico de um processo](docs/historico.png)

## Regras que o sistema garante

- **CPF e CNPJ:** confere os dígitos verificadores, inclusive do CNPJ com letras, usado desde julho de 2026.
- **Cadastros:** não aceita CPF, CNPJ, registro da OAB, tribunal ou processo repetido.
- **Processo:** cliente e parte contrária precisam ser pessoas diferentes, mas a mesma pessoa pode ser cliente em um processo e parte contrária em outro.
- **Datas:** recusa datas que não existem, como 31/02, e audiência anterior à abertura do processo.

## Como rodar

Você precisa do Java 17 ou mais novo.

### No Eclipse

1. Vá em **File > Import > Existing Projects into Workspace** e escolha a pasta do projeto.
2. Para começar com dados fictícios, rode `test/processo/CargaDados.java` como **Java Application**.

   **Atenção:** esse passo apaga o `data.bin` atual, se ele existir.

3. Rode `src/processo/main/Main.java`.

### No terminal (PowerShell)

```
javac -encoding UTF-8 -d bin (Get-ChildItem src, test -Recurse -Filter *.java).FullName
java -cp bin processo.CargaDados
java -cp bin processo.main.Main
```

## Como o código está organizado

| Pacote | Função |
| --- | --- |
| `model` | classes do domínio, cada uma validando os próprios dados |
| `controller` | regras que envolvem mais de um cadastro |
| `controller.dtos` | objetos simples que levam dados entre as telas e os controladores |
| `view` | telas em Swing |
| `persistence` | leitura e gravação do arquivo de dados |
| `exception` | um tipo de erro para cada situação |
| `util` | datas e documentos |

As telas nunca acessam o modelo para gravar: elas enviam um DTO ao controlador, que valida, altera e salva.

## Classes principais

```mermaid
classDiagram
    class Pessoa {
        <<abstract>>
        +getCadastroRF() String
    }
    Pessoa <|-- PessoaFisica
    Pessoa <|-- PessoaJuridica
    PessoaFisica <|-- Advogado
    PessoaJuridica --> PessoaFisica : preposto
    PessoaFisica --> Cpf
    PessoaJuridica --> Cnpj
    Pessoa --> Email
    Processo --> Tribunal
    Processo --> Pessoa : cliente e parte contrária
    Processo --> EFaseProcesso
    Processo *-- Audiencia
    Processo *-- Despesa
    Audiencia --> Advogado
```

## Decisões técnicas

- **Herança e polimorfismo:** `getCadastroRF()` devolve CPF ou CNPJ conforme o tipo da pessoa, e o resto do sistema não precisa saber qual é.
- **Objetos sempre válidos:** CPF, CNPJ e e-mail são classes próprias. Se o objeto existe, o dado já foi conferido.
- **Gravação segura:** os dados vão primeiro para um arquivo temporário, que depois substitui o original. Se o arquivo estiver danificado, o programa avisa e não grava por cima.

## Testes

`test/processo/SistemaTest.java` faz 183 verificações das regras acima. Rode como **Java Application** no Eclipse ou no terminal:

```
java -cp bin processo.SistemaTest
```

Os dados cadastrados são guardados antes do teste e devolvidos no final.

## Autoria e uso de IA

- **Base do professor:** a disciplina forneceu o cadastro de tribunal completo, em todas as camadas, além das classes `MainController`, `Serializer`, `MenuView` e `Main`. O resto do sistema segue esse modelo.
- **IA:** as demais classes e os testes foram escritos com o Claude, da Anthropic. O professor permite o uso de IA, desde que o aluno domine o código.
- **Meu papel:** levei as dúvidas de requisitos ao professor, decidi o que entraria no sistema, testei as versões e estudei o código para explicá-lo.

## Limitações

- Os dados ficam em um arquivo local, então o sistema atende um usuário por vez.
- Cadastros não podem ser editados nem apagados. Só a fase do processo pode mudar.
