package processo.controller;

import processo.controller.dtos.AdvogadoDto;
import processo.controller.dtos.PessoaFisicaDto;
import processo.controller.dtos.PessoaJuridicaDto;
import processo.exception.PessoaException;

public class PessoaControllerTest {

	public static void main(String[] args) {

		PessoaController pessoaController = new PessoaController();

		PessoaFisicaDto pessoaFisicaDto;
		PessoaJuridicaDto pessoaJuridicaDto;
		AdvogadoDto advogadoDto;

		System.out.println("\nCriando Pessoa Fisica");
		try {
			pessoaFisicaDto = new PessoaFisicaDto("Maria Silva", "maria@exemplo.com", "(21) 99999-1111", "529.982.247-25");
			pessoaController.addPessoaFisica(pessoaFisicaDto);
			System.out.println(pessoaController.getPessoaByCadastroRF("52998224725"));
		} catch (PessoaException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nRecriando Pessoa Fisica (mesmo CPF sem mascara)");
		try {
			pessoaFisicaDto = new PessoaFisicaDto("Maria S.", "", "", "52998224725");
			pessoaController.addPessoaFisica(pessoaFisicaDto);
		} catch (PessoaException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nCriando Pessoa Fisica com e-mail invalido");
		try {
			pessoaFisicaDto = new PessoaFisicaDto("Joao Souza", "joao@", "", "252.955.473-02");
			pessoaController.addPessoaFisica(pessoaFisicaDto);
		} catch (PessoaException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nCriando Pessoa Juridica com preposto inexistente");
		try {
			pessoaJuridicaDto = new PessoaJuridicaDto("Empresa XYZ Ltda", "", "", "11.222.333/0001-81", "788.901.524-00");
			pessoaController.addPessoaJuridica(pessoaJuridicaDto);
		} catch (PessoaException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nCriando Pessoa Juridica");
		try {
			pessoaJuridicaDto = new PessoaJuridicaDto("Empresa XYZ Ltda", "contato@xyz.com.br", "(21) 3333-4444",
					"11.222.333/0001-81", "529.982.247-25");
			pessoaController.addPessoaJuridica(pessoaJuridicaDto);
			System.out.println(pessoaController.getPessoaByCadastroRF("11.222.333/0001-81"));
		} catch (PessoaException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nCriando Advogado");
		try {
			advogadoDto = new AdvogadoDto("Ana Costa", "ana@adv.com.br", "", "699.197.341-60", "RJ123456");
			pessoaController.addAdvogado(advogadoDto);
			System.out.println(pessoaController.getAdvogadoByCpf("699.197.341-60"));
		} catch (PessoaException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nCriando Advogado com Registro repetido");
		try {
			advogadoDto = new AdvogadoDto("Pedro Alves", "", "", "798.909.402-99", "rj123456");
			pessoaController.addAdvogado(advogadoDto);
		} catch (PessoaException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nBuscando DTOs");
		pessoaFisicaDto = pessoaController.getPessoaFisicaDtoByCpf("529.982.247-25");
		System.out.println(pessoaFisicaDto.getNome() + " - " + pessoaFisicaDto.getCpf());

		pessoaJuridicaDto = pessoaController.getPessoaJuridicaDtoByCnpj("11222333000181");
		System.out.println(pessoaJuridicaDto.getNome() + " - " + pessoaJuridicaDto.getCnpj()
				+ " - Preposto: " + pessoaJuridicaDto.getCpfPreposto());

		// a Maria nao e advogada, entao a busca de advogado retorna null
		System.out.println(pessoaController.getAdvogadoDtoByCpf("529.982.247-25"));

	}

}
