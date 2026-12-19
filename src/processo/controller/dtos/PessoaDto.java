package processo.controller.dtos;

public abstract class PessoaDto {

	private final String nome;
	private final String email;
	private final String telefone;

	public PessoaDto(String nome, String email, String telefone) {
		this.nome = nome;
		this.email = email;
		this.telefone = telefone;
	}

	public String getNome() {
		return nome;
	}

	public String getEmail() {
		return email;
	}

	public String getTelefone() {
		return telefone;
	}

	// CPF ou CNPJ, conforme a subclasse (mesma ideia do getCadastroRF da Pessoa)
	public abstract String getCadastroRF();

}
