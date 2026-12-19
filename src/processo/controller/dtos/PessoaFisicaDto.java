package processo.controller.dtos;

public class PessoaFisicaDto extends PessoaDto {

	private final String cpf;

	public PessoaFisicaDto(String nome, String email, String telefone, String cpf) {
		super(nome, email, telefone);
		this.cpf = cpf;
	}

	public String getCpf() {
		return cpf;
	}

	@Override
	public String getCadastroRF() {
		return cpf;
	}

}
