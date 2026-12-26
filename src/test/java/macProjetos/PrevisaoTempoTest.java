package macProjetos;

import org.junit.Test;
import static org.junit.Assert.*;
import weka.classifiers.trees.J48;
import weka.core.Instances;

public class PrevisaoTempoTest {
    @Test public void consultasSucessivas() throws Exception {
        var modelo = new PrevisaoTempo();
        assertEquals("Nublado", modelo.classificar(25,75,5));
        assertEquals("Chuvoso", modelo.classificar(30,85,20));
        assertEquals("Nublado", modelo.classificar(25,75,5));
    }

    @Test public void valoresInvalidos() throws Exception {
        var modelo = new PrevisaoTempo();
        for (double[] x : new double[][]{{25,-1,5},{25,101,5},{25,40,-1},
                {Double.NaN,40,0},{25,Double.POSITIVE_INFINITY,0},{25,40,Double.NaN}}) {
            assertThrows(IllegalArgumentException.class, () -> modelo.classificar(x[0],x[1],x[2]));
        }
    }

    @Test public void separadorDecimal() {
        assertEquals(25.5, PrevisaoTempo.numero("25,5"), 0);
        assertEquals(25.5, PrevisaoTempo.numero("25.5"), 0);
    }

    @Test public void avaliacaoDeixandoUmExemploDeFora() throws Exception {
        Instances dados = PrevisaoTempo.exemplos();
        assertEquals(10, dados.size());
        int acertos = 0;
        int[] total = new int[3], corretos = new int[3];
        for (int i = 0; i < dados.size(); i++) {
            Instances treino = new Instances(dados);
            var teste = treino.remove(i);
            teste.setDataset(treino);
            int real = (int) teste.classValue();
            teste.setClassMissing();
            var modelo = new J48();
            modelo.buildClassifier(treino);
            double resultado = modelo.classifyInstance(teste);
            assertTrue(resultado >= 0 && resultado < 3);
            total[real]++;
            if (resultado == real) {
                acertos++;
                corretos[real]++;
            }
        }
        System.out.println("Acertos: " + acertos + "/" + dados.size());
        for (int i = 0; i < 3; i++)
            System.out.println(dados.classAttribute().value(i) + ": " + corretos[i] + "/" + total[i]);
    }
}
