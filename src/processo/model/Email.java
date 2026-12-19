package processo.model;

import java.io.Serializable;

import processo.exception.EmailException;

public class Email implements Serializable {

	private static final long serialVersionUID = 741040878486613945L;

	private final String endereco;

	public Email(String endereco) throws EmailException {

		if (endereco == null || endereco.isBlank()) {
			throw new EmailException("E-mail é obrigatório.");
		}

		String texto = endereco.trim().toLowerCase();

		// formato usuario@dominio.extensao
		if (!texto.matches("[a-z0-9._-]+@[a-z0-9.-]+\\.[a-z]{2,}")) {
			throw new EmailException("E-mail inválido: " + endereco);
		}

		this.endereco = texto;
	}

	public String getEndereco() {
		return endereco;
	}

	@Override
	public String toString() {
		return endereco;
	}

}
