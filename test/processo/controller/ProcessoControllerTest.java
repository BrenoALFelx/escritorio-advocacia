package processo.controller;

import java.time.LocalDate;

import processo.controller.dtos.AdvogadoDto;
import processo.controller.dtos.AudienciaDto;
import processo.controller.dtos.DespesaDto;
import processo.controller.dtos.HonorariosDto;
import processo.controller.dtos.PessoaFisicaDto;
import processo.controller.dtos.PessoaJuridicaDto;
import processo.controller.dtos.ProcessoDto;
import processo.controller.dtos.TribunalDto;
import processo.exception.PessoaException;
import processo.exception.ProcessoException;
import processo.exception.TribunalException;
import processo.model.EFaseProcesso;

/*
 * O ProcessoController busca Tribunal e Pessoas nos outros controllers pelo MainController,
 * por isso aqui e preciso carregar o MainController antes (load).
 * Os dados do teste ficam gravados no data.bin - apague o arquivo para comecar do zero.
 */
public class ProcessoControllerTest {

	public static void main(String[] args) {

		MainController.load();

		TribunalController tribunalController = MainController.getTribunalController();
		PessoaController pessoaController = MainController.getPessoaController();
		ProcessoController processoController = MainController.getProcessoController();

		System.out.println("\nPreparando Tribunal e Pessoas");
		try {
			tribunalController.addTribunal(new TribunalDto("TRT1", "Tribunal Regional do Trabalho", "1a Regional"));

			pessoaController.addPessoaFisica(new PessoaFisicaDto("Maria Silva", "maria@exemplo.com", "", "529.982.247-25"));
			pessoaController.addPessoaFisica(new PessoaFisicaDto("Carlos Lima", "", "", "788.901.524-00"));
			pessoaController.addPessoaJuridica(new PessoaJuridicaDto("Empresa XYZ Ltda", "", "", "11.222.333/0001-81",
					"788.901.524-00"));
			pessoaController.addAdvogado(new AdvogadoDto("Ana Costa", "", "", "699.197.341-60", "RJ123456"));

		} catch (TribunalException | PessoaException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nCriando Processo 1 (Maria x Empresa XYZ)");
		try {
			processoController.addProcesso(new ProcessoDto("0100234-56.2025.5.01.0001", LocalDate.of(2025, 3, 10),
					EFaseProcesso.INICIAL, "TRT1", "529.982.247-25", "11.222.333/0001-81"));
			System.out.println(processoController.getProcessoByNumero("0100234-56.2025.5.01.0001"));
		} catch (ProcessoException e) {
			System.out.println(e.getMessage());
		}

		// a mesma pessoa pode ser cliente em um processo e parte contraria em outro
		System.out.println("\nCriando Processo 2 (Empresa XYZ x Maria)");
		try {
			processoController.addProcesso(new ProcessoDto("0200555-11.2024.5.01.0002", LocalDate.of(2024, 7, 1),
					EFaseProcesso.RECURSO, "TRT1", "11222333000181", "52998224725"));
			System.out.println(processoController.getProcessoByNumero("0200555-11.2024.5.01.0002"));
		} catch (ProcessoException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nCriando Processo com tribunal inexistente");
		try {
			processoController.addProcesso(new ProcessoDto("0300000-00.2025.8.19.0001", LocalDate.of(2025, 1, 2),
					EFaseProcesso.INICIAL, "TJRJ", "529.982.247-25", "11.222.333/0001-81"));
		} catch (ProcessoException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nRecriando Processo 1");
		try {
			processoController.addProcesso(new ProcessoDto("0100234-56.2025.5.01.0001", LocalDate.of(2025, 3, 10),
					EFaseProcesso.INICIAL, "TRT1", "529.982.247-25", "11.222.333/0001-81"));
		} catch (ProcessoException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nAudiencias, custas e honorarios do Processo 1");
		try {
			processoController.addAudiencia(new AudienciaDto("0100234-56.2025.5.01.0001", LocalDate.of(2025, 5, 20),
					"Tentativa de conciliacao sem acordo", "699.197.341-60"));
			processoController.addCusta(new DespesaDto("0100234-56.2025.5.01.0001", LocalDate.of(2025, 3, 10),
					"Copias e autenticacoes", 45.90));
			processoController.addHonorarios(new HonorariosDto("0100234-56.2025.5.01.0001", LocalDate.of(2025, 5, 20),
					"699.197.341-60", 1500.00));
			processoController.alterarFase("0100234-56.2025.5.01.0001", EFaseProcesso.INSTRUCAO);
		} catch (ProcessoException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nAudiencia com advogado que nao e advogado");
		try {
			processoController.addAudiencia(new AudienciaDto("0100234-56.2025.5.01.0001", LocalDate.of(2025, 6, 1),
					"Teste", "529.982.247-25"));
		} catch (ProcessoException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nHistorico do Processo 1");
		try {
			for (String linha : processoController.getHistorico("0100234-56.2025.5.01.0001"))
				System.out.println(linha);
		} catch (ProcessoException e) {
			System.out.println(e.getMessage());
		}

	}

}
