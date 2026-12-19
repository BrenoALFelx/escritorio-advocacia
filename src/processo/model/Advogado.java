package processo.model;

import processo.exception.PessoaException;

public class Advogado extends PessoaFisica {

	private static final long serialVersionUID = -3129208899775963673L;

	private final String registro;	// inscricao na OAB

	public Advogado(String nome, Email email, String telefone, Cpf cpf, String registro) throws PessoaException {

		super(nome, email, telefone, cpf);

		if (registro == null || registro.isBlank()) {
			throw new PessoaException("Registro é obrigatório.");
		}

		this.registro = registro.trim().toUpperCase();
	}

	public String getRegistro() {
		return registro;
	}

	@Override
	public String toString() {
		return super.toString() + " - OAB " + registro;
	}

}
