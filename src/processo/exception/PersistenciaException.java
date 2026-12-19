package processo.exception;

// erro ao ler ou gravar o arquivo de dados
// e RuntimeException porque as telas nao tem como corrigir: o Main mostra a mensagem
public class PersistenciaException extends RuntimeException {

	private static final long serialVersionUID = 2718281828459045235L;

	public PersistenciaException(String message, Throwable cause) {
		super(message, cause);
	}

}
