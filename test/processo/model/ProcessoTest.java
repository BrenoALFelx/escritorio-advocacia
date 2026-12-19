package processo.model;

import java.time.LocalDate;

import processo.exception.PessoaException;
import processo.exception.ProcessoException;
import processo.exception.TribunalException;

public class ProcessoTest {

	public static void main(String[] args) {

		Tribunal tribunal;
		PessoaFisica cliente;
		PessoaJuridica parteContraria;
		Advogado advogado;

		try {
			tribunal = new Tribunal("TRT1", "Tribunal Regional do Trabalho", "1a Regional");
			cliente = new PessoaFisica("Maria Silva", null, null, new Cpf("529.982.247-25"));
			PessoaFisica preposto = new PessoaFisica("Carlos Lima", null, null, new Cpf("788.901.524-00"));
			parteContraria = new PessoaJuridica("Empresa XYZ Ltda", null, null, new Cnpj("11.222.333/0001-81"),
					preposto);
			advogado = new Advogado("Ana Costa", null, null, new Cpf("699.197.341-60"), "RJ123456");

		} catch (TribunalException | PessoaException e) {
			System.out.println("Erro na preparacao do teste: " + e.getMessage());
			return;
		}

		Processo processo = null;

		System.out.println("\nCriando processo");
		try {
			processo = new Processo("0100234-56.2025.5.01.0001", LocalDate.of(2025, 3, 10), EFaseProcesso.INICIAL,
					tribunal, cliente, parteContraria);
			System.out.println(processo);

		} catch (ProcessoException e) {
			System.out.println("Erro na criacao de Processo: " + e.getMessage());
		}

		System.out.println("\nAudiencias");
		try {
			processo.addAudiencia(LocalDate.of(2025, 5, 20), "Tentativa de conciliacao sem acordo", advogado);
			processo.addAudiencia(LocalDate.of(2025, 8, 14), "Juntar documentos em 15 dias", advogado);
			processo.setFase(EFaseProcesso.INSTRUCAO);

		} catch (ProcessoException e) {
			System.out.println("Erro na inclusao de Audiencia: " + e.getMessage());
		}

		// audiencia antes da abertura do processo
		try {
			processo.addAudiencia(LocalDate.of(2025, 1, 5), "Audiencia invalida", advogado);

		} catch (ProcessoException e) {
			System.out.println("Erro na inclusao de Audiencia: " + e.getMessage());
		}

		for (String audiencia : processo.getAudiencias())
			System.out.println(audiencia);

		System.out.println("\nCustas");
		try {
			processo.addCusta(LocalDate.of(2025, 3, 10), "Copias e autenticacoes", 45.90);
			processo.addCusta(LocalDate.of(2025, 5, 20), "Viagem para audiencia", 230.00);
			processo.addHonorarios(LocalDate.of(2025, 8, 14), advogado, 1500.00);

		} catch (ProcessoException e) {
			System.out.println("Erro na inclusao de Custa: " + e.getMessage());
		}

		try {
			processo.addCusta(LocalDate.of(2025, 9, 1), "Valor negativo", -10.00);

		} catch (ProcessoException e) {
			System.out.println("Erro na inclusao de Custa: " + e.getMessage());
		}

		for (String custa : processo.getCustas())
			System.out.println(custa);

		System.out.println(String.format("Total: R$ %.2f", processo.getTotalCustas()));

		System.out.println("\n" + processo);

		System.out.println("\nErros na criacao de Processo");
		try {
			new Processo("", LocalDate.of(2025, 3, 10), EFaseProcesso.INICIAL, tribunal, cliente, parteContraria);

		} catch (ProcessoException e) {
			System.out.println("Erro na criacao de Processo: " + e.getMessage());
		}

		try {
			new Processo("0001", LocalDate.now().plusDays(1), EFaseProcesso.INICIAL, tribunal, cliente,
					parteContraria);

		} catch (ProcessoException e) {
			System.out.println("Erro na criacao de Processo: " + e.getMessage());
		}

		try {
			new Processo("0002", LocalDate.of(2025, 3, 10), EFaseProcesso.INICIAL, tribunal, cliente, cliente);

		} catch (ProcessoException e) {
			System.out.println("Erro na criacao de Processo: " + e.getMessage());
		}

		try {
			new Processo("0003", LocalDate.of(2025, 3, 10), EFaseProcesso.INICIAL, null, cliente, parteContraria);

		} catch (ProcessoException e) {
			System.out.println("Erro na criacao de Processo: " + e.getMessage());
		}

	}

}
