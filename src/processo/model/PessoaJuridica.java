package processo.model;

import processo.exception.PessoaException;

public class PessoaJuridica extends Pessoa {

	private static final long serialVersionUID = -2748387321088195201L;

	private final Cnpj cnpj;

	private PessoaFisica preposto;

	public PessoaJuridica(String nome, Email email, String telefone, Cnpj cnpj, PessoaFisica preposto)
			throws PessoaException {

		super(nome, email, telefone);

		if (cnpj == null) {
			throw new PessoaException("CNPJ é obrigatório.");
		}

		if (preposto == null) {
			throw new PessoaException("Preposto é obrigatório.");
		}

		this.cnpj = cnpj;
		this.preposto = preposto;
	}

	public Cnpj getCnpj() {
		return cnpj;
	}

	public PessoaFisica getPreposto() {
		return preposto;
	}

	public void setPreposto(PessoaFisica preposto) throws PessoaException {

		if (preposto == null) {
			throw new PessoaException("Preposto é obrigatório.");
		}

		this.preposto = preposto;
	}

	@Override
	public String getCadastroRF() {
		return cnpj.toString();
	}

	@Override
	public String toString() {
		return super.toString() + " - Preposto: " + preposto.getNome();
	}

}
