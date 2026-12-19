package processo.model;

import processo.exception.PessoaException;

public class PessoaFisica extends Pessoa {

	private static final long serialVersionUID = -2292021220961156821L;

	private final Cpf cpf;

	public PessoaFisica(String nome, Email email, String telefone, Cpf cpf) throws PessoaException {

		super(nome, email, telefone);

		if (cpf == null) {
			throw new PessoaException("CPF é obrigatório.");
		}

		this.cpf = cpf;
	}

	public Cpf getCpf() {
		return cpf;
	}

	@Override
	public String getCadastroRF() {
		return cpf.toString();
	}

}
