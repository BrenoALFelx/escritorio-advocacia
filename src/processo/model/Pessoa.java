package processo.model;

import java.io.Serializable;

import processo.exception.PessoaException;

// cliente ou parte contraria e definido no Processo (a mesma pessoa pode ser os dois)
public abstract class Pessoa implements Serializable {

	private static final long serialVersionUID = -7178904724778996487L;

	private String nome;
	private Email email;
	private String telefone;

	public Pessoa(String nome, Email email, String telefone) throws PessoaException {

		if (nome == null || nome.isBlank()) {
			throw new PessoaException("Nome é obrigatório.");
		}

		this.nome = nome;
		this.email = email;
		this.telefone = telefone;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) throws PessoaException {

		if (nome == null || nome.isBlank()) {
			throw new PessoaException("Nome é obrigatório.");
		}

		this.nome = nome;
	}

	public Email getEmail() {
		return email;
	}

	public void setEmail(Email email) {
		this.email = email;
	}

	public String getTelefone() {
		return telefone;
	}

	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}

	// CPF ou CNPJ, depende da subclasse
	public abstract String getCadastroRF();

	@Override
	public String toString() {
		return getCadastroRF() + " - " + nome;
	}

}
