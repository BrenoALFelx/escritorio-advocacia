package processo.controller.dtos;

public class AdvogadoDto extends PessoaFisicaDto {

	private final String registro;

	public AdvogadoDto(String nome, String email, String telefone, String cpf, String registro) {
		super(nome, email, telefone, cpf);
		this.registro = registro;
	}

	public String getRegistro() {
		return registro;
	}

}
