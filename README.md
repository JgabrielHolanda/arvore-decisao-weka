# Classificação de condições do tempo com Java e Weka

Projeto acadêmico de Matemática Aplicada à Computação. Uma árvore de decisão J48 recebe temperatura, umidade e velocidade do vento e classifica a entrada como **Ensolarado**, **Nublado** ou **Chuvoso**.

A base contém dez exemplos didáticos, sem datas, localização ou horizonte de previsão. O exercício mostra como uma árvore aprende regras a partir de exemplos rotulados. Não há dados suficientes para prever o tempo real.

## Executar

Use JDK 21 e Maven 3.9 com acesso à internet na primeira execução. Na pasta do arquivo `pom.xml`, execute:

```sh
mvn compile exec:java
```

Informe os três valores em uma linha, separados por espaços, na ordem temperatura (°C), umidade (%) e vento (km/h). Use ponto ou vírgula nos decimais. Digite `sair` para encerrar.

| Entrada | Resultado com a base completa |
| --- | --- |
| 25 75 5 | Nublado |
| 28 80 10 | Ensolarado |
| 30 85 20 | Chuvoso |

O programa treina a árvore uma vez por sessão. A classe de cada nova entrada fica desconhecida até a classificação. O programa rejeita umidade fora de 0 a 100%, vento negativo e valores não finitos.

## O que a árvore aprendeu?

Para imprimir as regras da árvore treinada com os dez registros, execute:

```sh
mvn compile exec:java -Dexec.args=--arvore
```

O J48 da Weka 3.8.6 selecionou apenas o vento para separar as classes.

| Vento em km/h | Classe atribuída |
| --- | --- |
| Até 5 | Nublado |
| Acima de 5 até 10 | Ensolarado |
| Acima de 10 até 15 | Nublado |
| Acima de 15 | Chuvoso |

Experimente variar apenas a temperatura e a umidade, mantendo o vento em 10 km/h. A resposta permanece a mesma. Essa regra reflete os exemplos escolhidos e não estabelece uma relação meteorológica geral.

## Testes e avaliação

```sh
mvn test
```

Os testes verificam consultas sucessivas, entradas inválidas, separadores decimais e a avaliação por exclusão de um exemplo por vez (*leave-one-out*). Em cada uma das dez rodadas, o teste treina uma nova árvore com nove registros e classifica o registro restante sem informar seu rótulo.

| Classe real | Acertos | Exemplos avaliados |
| --- | ---: | ---: |
| Ensolarado | 0 | 2 |
| Nublado | 0 | 4 |
| Chuvoso | 3 | 4 |
| **Total** | **3** | **10** |

A árvore completa acerta os dez exemplos usados no treino, mas a validação obteve apenas **30%**. Uma regra fixa que sempre responde “Chuvoso” acertaria quatro dos dez casos. A amostra é pequena e o resultado não sustenta o uso do modelo para decisões reais.

## Arquivos

- [PrevisaoTempo.java](src/main/java/macProjetos/PrevisaoTempo.java) contém a base de exemplos, o treinamento e o terminal.
- [PrevisaoTempoTest.java](src/test/java/macProjetos/PrevisaoTempoTest.java) contém os testes e a avaliação por classe.
- [pom.xml](pom.xml) define as dependências e a classe principal.
