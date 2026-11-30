import java.io.IOException;

public interface Persistivel {
    void salvarDados(String caminhoArquivo) throws IOException;
    void carregarDados(String caminhoArquivo) throws IOException, ClassNotFoundException;
}
