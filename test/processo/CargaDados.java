package processo;

import java.io.File;
import java.time.LocalDate;

import processo.controller.MainController;
import processo.controller.PessoaController;
import processo.controller.ProcessoController;
import processo.controller.TribunalController;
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
 * Carga de dados para teste da aplicacao.
 *
 * Apaga o data.bin atual e gera um novo com tribunais, pessoas, advogados e processos
 * de exemplo (com audiencias, custas e honorarios). Esse data.bin e o arquivo de
 * persistencia entregue junto com o projeto.
 *
 * Para rodar: botao direito, Run As, Java Application. Depois F5 no projeto.
 */
public class CargaDados {

	public static void main(String[] args) {

		// comeca do zero para a carga nao duplicar dados
		new File("data.bin").delete();

		MainController.load();

		TribunalController tribunalController = MainController.getTribunalController();
		PessoaController pessoaController = MainController.getPessoaController();
		ProcessoController processoController = MainController.getProcessoController();

		try {
			System.out.println("Cadastrando tribunais...");

			tribunalController.addTribunal(new TribunalDto("TRT1", "Tribunal Regional do Trabalho da 1ª Região", "Rio de Janeiro"));
			tribunalController.addTribunal(new TribunalDto("TJRJ", "Tribunal de Justiça do Estado do Rio de Janeiro", "Comarca da Capital"));
			tribunalController.addTribunal(new TribunalDto("TRF2", "Tribunal Regional Federal da 2ª Região", "Seção Judiciária do Rio de Janeiro"));
			tribunalController.addTribunal(new TribunalDto("TJSP", "Tribunal de Justiça do Estado de São Paulo", "Foro Central Cível"));

			System.out.println("Cadastrando pessoas físicas...");

			pessoaController.addPessoaFisica(new PessoaFisicaDto("Maria Aparecida Silva", "maria.silva@exemplo.com", "(21) 99812-4410", "158.813.998-03"));
			pessoaController.addPessoaFisica(new PessoaFisicaDto("João Carlos Pereira", "joaocpereira@exemplo.com", "(21) 98765-1023", "698.797.309-17"));
			pessoaController.addPessoaFisica(new PessoaFisicaDto("Ana Beatriz Souza", "", "(21) 97654-3321", "114.170.753-50"));
			pessoaController.addPessoaFisica(new PessoaFisicaDto("Carlos Eduardo Lima", "carlos.lima@exemplo.com", "(21) 3344-5566", "645.568.151-77"));
			pessoaController.addPessoaFisica(new PessoaFisicaDto("Fernanda Rocha", "fernanda@exemplo.com", "(11) 3222-1100", "884.472.940-72"));
			pessoaController.addPessoaFisica(new PessoaFisicaDto("Ricardo Alves", "ricardo.alves@exemplo.com", "(21) 2555-7788", "557.616.987-57"));

			System.out.println("Cadastrando advogados...");

			pessoaController.addAdvogado(new AdvogadoDto("Juliana Martins", "juliana@exemplo.com", "(21) 99111-2233", "168.976.846-00", "RJ123456"));
			pessoaController.addAdvogado(new AdvogadoDto("Paulo Mendes", "paulo@exemplo.com", "(21) 99222-3344", "978.809.320-54", "RJ234567"));
			pessoaController.addAdvogado(new AdvogadoDto("Camila Nunes", "camila@exemplo.com", "(11) 99333-4455", "819.672.731-38", "SP345678"));

			System.out.println("Cadastrando pessoas jurídicas...");

			pessoaController.addPessoaJuridica(new PessoaJuridicaDto("Comércio Atlântico Ltda", "contato@exemplo.com", "(21) 3344-5500", "33.456.789/0001-49", "645.568.151-77"));
			pessoaController.addPessoaJuridica(new PessoaJuridicaDto("Transportes Rio Norte S.A.", "juridico@exemplo.com", "(21) 2555-7700", "07.123.456/0001-98", "557.616.987-57"));

			// CNPJ alfanumerico (empresa aberta depois de jul/2026)
			pessoaController.addPessoaJuridica(new PessoaJuridicaDto("Construtora Horizonte Ltda", "contato@exemplo.com", "(11) 3222-1000", "5R.T9K.Q2L/0001-17", "884.472.940-72"));

			System.out.println("Cadastrando processos...");

			// processo 1: reclamacao trabalhista - Maria (cliente) x Comercio Atlantico
			String processo1 = "0102345-67.2024.5.01.0012";

			processoController.addProcesso(new ProcessoDto(processo1, LocalDate.of(2024, 4, 15), EFaseProcesso.INICIAL,
					"TRT1", "158.813.998-03", "33.456.789/0001-49"));

			processoController.addCusta(new DespesaDto(processo1, LocalDate.of(2024, 4, 15), "Cópias e autenticação de documentos", 58.40));
			processoController.addAudiencia(new AudienciaDto(processo1, LocalDate.of(2024, 6, 20),
					"Conciliação sem acordo. Designada audiência de instrução.", "168.976.846-00"));
			processoController.addCusta(new DespesaDto(processo1, LocalDate.of(2024, 6, 20), "Deslocamento para audiência", 85.00));
			processoController.addAudiencia(new AudienciaDto(processo1, LocalDate.of(2024, 9, 12),
					"Juntar recibos de pagamento no prazo de 10 dias.", "168.976.846-00"));
			processoController.addHonorarios(new HonorariosDto(processo1, LocalDate.of(2024, 9, 12), "168.976.846-00", 2500.00));
			processoController.alterarFase(processo1, EFaseProcesso.INSTRUCAO);

			// processo 2: cobranca - Comercio Atlantico (cliente) x Joao
			String processo2 = "0801234-11.2023.8.19.0001";

			processoController.addProcesso(new ProcessoDto(processo2, LocalDate.of(2023, 8, 10), EFaseProcesso.INICIAL,
					"TJRJ", "33.456.789/0001-49", "698.797.309-17"));

			processoController.addCusta(new DespesaDto(processo2, LocalDate.of(2023, 8, 10), "Custas iniciais", 412.75));
			processoController.addAudiencia(new AudienciaDto(processo2, LocalDate.of(2023, 11, 7),
					"Réu não compareceu. Apresentar memoriais em 15 dias.", "978.809.320-54"));
			processoController.addCusta(new DespesaDto(processo2, LocalDate.of(2023, 11, 21), "Envio de memoriais por correio", 32.90));
			processoController.addHonorarios(new HonorariosDto(processo2, LocalDate.of(2024, 2, 5), "978.809.320-54", 3800.00));
			processoController.alterarFase(processo2, EFaseProcesso.DECISAO);

			// processo 3: acao federal em fase de recurso - Transportes Rio Norte (cliente) x Ana Beatriz
			String processo3 = "5012345-22.2022.4.02.5101";

			processoController.addProcesso(new ProcessoDto(processo3, LocalDate.of(2022, 3, 3), EFaseProcesso.INICIAL,
					"TRF2", "07.123.456/0001-98", "114.170.753-50"));

			processoController.addAudiencia(new AudienciaDto(processo3, LocalDate.of(2022, 7, 18),
					"Produção de prova pericial deferida.", "978.809.320-54"));
			processoController.addCusta(new DespesaDto(processo3, LocalDate.of(2022, 8, 1), "Honorários do perito judicial", 1800.00));
			processoController.addAudiencia(new AudienciaDto(processo3, LocalDate.of(2023, 2, 9),
					"Sentença desfavorável. Avaliar interposição de recurso.", "168.976.846-00"));
			processoController.addCusta(new DespesaDto(processo3, LocalDate.of(2023, 2, 20), "Preparo do recurso", 950.30));
			processoController.addHonorarios(new HonorariosDto(processo3, LocalDate.of(2023, 2, 20), "978.809.320-54", 5200.00));
			processoController.addHonorarios(new HonorariosDto(processo3, LocalDate.of(2023, 2, 20), "168.976.846-00", 1500.00));
			processoController.alterarFase(processo3, EFaseProcesso.RECURSO);

			// processo 4: Joao agora e cliente (no processo 2 ele e a parte contraria)
			String processo4 = "1000123-45.2025.8.26.0100";

			processoController.addProcesso(new ProcessoDto(processo4, LocalDate.of(2025, 10, 6), EFaseProcesso.INICIAL,
					"TJSP", "698.797.309-17", "5R.T9K.Q2L/0001-17"));

			processoController.addCusta(new DespesaDto(processo4, LocalDate.of(2025, 10, 6), "Custas iniciais", 389.60));
			processoController.addCusta(new DespesaDto(processo4, LocalDate.of(2025, 10, 20), "Viagem Rio - São Paulo", 640.00));

		} catch (TribunalException | PessoaException | ProcessoException e) {
			System.out.println("Erro na carga de dados: " + e.getMessage());
			return;
		}

		System.out.println("\nCarga concluída:");
		System.out.println(tribunalController.getTribunalDtoList().size() + " tribunais");
		System.out.println(pessoaController.getPessoaFisicaDtoList().size() + " pessoas físicas (incluindo advogados)");
		System.out.println(pessoaController.getAdvogadoDtoList().size() + " advogados");
		System.out.println(pessoaController.getPessoaJuridicaDtoList().size() + " pessoas jurídicas");
		System.out.println(processoController.getProcessoDtoList().size() + " processos");

		try {
			System.out.println("\nExemplo - histórico do processo 3:\n");
			for (String linha : processoController.getHistorico("5012345-22.2022.4.02.5101"))
				System.out.println(linha);

		} catch (ProcessoException e) {
			System.out.println(e.getMessage());
		}

		System.out.println("\nArquivo data.bin gerado. Dê F5 no projeto para ver o arquivo.");
	}

}
