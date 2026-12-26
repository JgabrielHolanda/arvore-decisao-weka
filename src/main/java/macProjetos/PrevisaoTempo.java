package macProjetos;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import weka.classifiers.trees.J48;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instances;

public class PrevisaoTempo {
    private final J48 arvore = new J48();
    private final Instances estrutura;

    public PrevisaoTempo() throws Exception {
        Instances dados = exemplos();
        arvore.buildClassifier(dados);
        estrutura = new Instances(dados, 0);
    }

    static Instances exemplos() {
        double[][] entradas = {
            {28,80,10}, {23,70,15}, {25,75,5}, {30,85,20}, {32,90,25},
            {20,65,10}, {22,70,5}, {25,75,15}, {27,80,20}, {29,85,25}
        };
        String[] rotulos = {
            "Ensolarado", "Nublado", "Nublado", "Chuvoso", "Chuvoso",
            "Ensolarado", "Nublado", "Nublado", "Chuvoso", "Chuvoso"
        };
        var atributos = new ArrayList<Attribute>();
        atributos.add(new Attribute("Temperatura"));
        atributos.add(new Attribute("Umidade"));
        atributos.add(new Attribute("Vento"));
        atributos.add(new Attribute("Condicao", List.of("Ensolarado", "Nublado", "Chuvoso")));
        Instances dados = new Instances("DadosTempo", atributos, entradas.length);
        dados.setClassIndex(3);
        for (int i = 0; i < entradas.length; i++) {
            double[] x = entradas[i];
            int classe = dados.classAttribute().indexOfValue(rotulos[i]);
            dados.add(new DenseInstance(1, new double[]{x[0], x[1], x[2], classe}));
        }
        return dados;
    }

    public String classificar(double temperatura, double umidade, double vento) throws Exception {
        if (!Double.isFinite(temperatura) || !Double.isFinite(umidade) || !Double.isFinite(vento))
            throw new IllegalArgumentException("Informe apenas números finitos.");
        if (umidade < 0 || umidade > 100)
            throw new IllegalArgumentException("A umidade deve estar entre 0 e 100%.");
        if (vento < 0)
            throw new IllegalArgumentException("A velocidade do vento não pode ser negativa.");

        var entrada = new DenseInstance(4);
        entrada.setDataset(estrutura);
        entrada.setValue(0, temperatura);
        entrada.setValue(1, umidade);
        entrada.setValue(2, vento);
        entrada.setClassMissing();
        int classe = (int) arvore.classifyInstance(entrada);
        return estrutura.classAttribute().value(classe);
    }

    static double numero(String texto) {
        return Double.parseDouble(texto.replace(',', '.'));
    }

    public static void main(String[] args) throws Exception {
        PrevisaoTempo modelo = new PrevisaoTempo();
        if (args.length == 1 && args[0].equals("--arvore")) {
            System.out.println(modelo.arvore);
            return;
        }
        System.out.println("Classificação didática de condições do tempo (J48)");
        try (Scanner teclado = new Scanner(System.in)) {
            while (true) {
                System.out.println("Temperatura (°C), umidade (%) e vento (km/h), separados por espaços. Ex.: 25 75 5. Para encerrar, digite sair.");
                if (!teclado.hasNextLine()) break;
                String linha = teclado.nextLine().trim();
                if (linha.equalsIgnoreCase("sair")) break;
                String[] campos = linha.split("\\s+");
                if (campos.length != 3) {
                    System.out.println("Informe três valores.");
                    continue;
                }
                try {
                    System.out.println("Classe: " + modelo.classificar(
                        numero(campos[0]), numero(campos[1]), numero(campos[2])));
                } catch (NumberFormatException e) {
                    System.out.println("Use números, por exemplo 25,5 75 5.");
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }
}
