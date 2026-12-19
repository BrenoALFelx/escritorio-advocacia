package processo.controller.dtos;

public class PessoaJuridicaDto extends PessoaDto {

	private final String cnpj;
	private final String cpfPreposto;

	public PessoaJuridicaDto(String nome, String email, String telefone, String cnpj, String cpfPreposto) {
		super(nome, email, telefone);
		this.cnpj = cnpj;
		this.cpfPreposto = cpfPreposto;
	}

	public String getCnpj() {
		return cnpj;
	}

	public String getCpfPreposto() {
		return cpfPreposto;
	}

	@Override
	public String getCadastroRF() {
		return cnpj;
	}

}
