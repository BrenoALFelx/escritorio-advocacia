package processo;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import processo.controller.MainController;
import processo.controller.PessoaController;
import processo.controller.ProcessoController;
import processo.controller.TribunalController;
import processo.controller.dtos.AdvogadoDto;
import processo.controller.dtos.AudienciaDto;
import processo.controller.dtos.DespesaDto;
import processo.controller.dtos.HonorariosDto;
import processo.controller.dtos.PessoaDto;
import processo.controller.dtos.PessoaFisicaDto;
import processo.controller.dtos.PessoaJuridicaDto;
import processo.controller.dtos.ProcessoDto;
import processo.controller.dtos.TribunalDto;
import processo.exception.AudienciaException;
import processo.exception.CnpjException;
import processo.exception.CpfException;
import processo.exception.DespesaException;
import processo.exception.EmailException;
import processo.exception.PersistenciaException;
import processo.exception.PessoaException;
import processo.exception.ProcessoException;
import processo.exception.TribunalException;
import processo.model.Advogado;
import processo.model.Cnpj;
import processo.model.Cpf;
import processo.model.EFaseProcesso;
import processo.model.Email;
import processo.model.Pessoa;
import processo.model.PessoaFisica;
import processo.model.PessoaJuridica;
import processo.model.Processo;
import processo.model.Tribunal;
import processo.util.DataUtil;

/*
 * Teste geral do sistema: verifica tudo o que o sistema DEVE fazer
 * e tudo o que ele NAO DEVE permitir (cada regra do enunciado).
 *
 * Para rodar: botao direito -> Run As -> Java Application.
 * No final aparece o total de testes que passaram e falharam.
 *
 * O teste usa os controllers de verdade (que gravam no data.bin). Para nao apagar
 * os dados ja cadastrados pelas telas, o data.bin e guardado como data.bin.bak
 * no inicio e devolvido no final.
 */
public class SistemaTest {

	private static int passou = 0;
	private static int falhou = 0;

	// bloco de codigo que deve lancar uma excecao (usado com lambda)
	private interface Acao {
		void executar() throws Exception;
	}

	public static void main(String[] args) {

		File dados = new File("data.bin");
		File backup = new File("data.bin.bak");

		backup.delete();
		dados.renameTo(backup);

		try {
			testarCpf();
			testarCnpj();
			testarEmail();
			testarDataUtil();
			testarTribunal();
			testarPessoaFisica();
			testarPessoaJuridica();
			testarAdvogado();
			testarProcesso();
			testarAudiencia();
			testarDespesa();

			MainController.load();

			testarTribunalController();
			testarPessoaController();
			testarProcessoController();
			testarPersistencia();
			testarArquivoDanificado();

		} catch (Exception e) {
			System.out.println("\nERRO INESPERADO: " + e);
			e.printStackTrace();
			falhou++;

		} finally {
			dados.delete();
			backup.renameTo(dados);
		}

		System.out.println("\n==================================================");
		System.out.println("Testes que passaram: " + passou);
		System.out.println("Testes que falharam: " + falhou);
		System.out.println(falhou == 0 ? "SISTEMA OK" : "EXISTEM FALHAS - verificar acima");
		System.out.println("==================================================");
	}

	// ---------------------------------------------------------------------------------------
	// metodos auxiliares
	// ---------------------------------------------------------------------------------------

	private static void titulo(String texto) {
		System.out.println("\n--- " + texto + " ---");
	}

	// confere uma condicao que deve ser verdadeira
	private static void verificar(String descricao, boolean condicao) {

		if (condicao) {
			System.out.println("[OK]     " + descricao);
			passou++;
		} else {
			System.out.println("[FALHOU] " + descricao);
			falhou++;
		}
	}

	// confere que a acao e recusada com a excecao esperada
	private static void esperarErro(String descricao, Class<? extends Exception> tipo, Acao acao) {

		try {
			acao.executar();
			System.out.println("[FALHOU] " + descricao + " -> deveria ter sido recusado");
			falhou++;

		} catch (Exception e) {

			if (tipo.isInstance(e)) {
				System.out.println("[OK]     " + descricao + " -> " + e.getMessage());
				passou++;
			} else {
				System.out.println("[FALHOU] " + descricao + " -> excecao errada: " + e);
				falhou++;
			}
		}
	}

	// confere que a acao e aceita (nao lanca excecao)
	private static void esperarSucesso(String descricao, Acao acao) {

		try {
			acao.executar();
			System.out.println("[OK]     " + descricao);
			passou++;

		} catch (Exception e) {
			System.out.println("[FALHOU] " + descricao + " -> " + e.getMessage());
			falhou++;
		}
	}

	// ---------------------------------------------------------------------------------------
	// camada model
	// ---------------------------------------------------------------------------------------

	private static void testarCpf() throws Exception {

		titulo("CPF");

		verificar("CPF valido com mascara", new Cpf("529.982.247-25").getNumero().equals("52998224725"));
		verificar("CPF valido sem mascara", new Cpf("52998224725").toString().equals("529.982.247-25"));
		verificar("CPF com espacos nas pontas", new Cpf(" 529.982.247-25 ").getNumero().equals("52998224725"));

		esperarErro("CPF vazio", CpfException.class, () -> new Cpf(""));
		esperarErro("CPF so com espacos", CpfException.class, () -> new Cpf("   "));
		esperarErro("CPF nulo", CpfException.class, () -> new Cpf(null));
		esperarErro("CPF com menos de 11 digitos", CpfException.class, () -> new Cpf("529.982.247"));
		esperarErro("CPF com mais de 11 digitos", CpfException.class, () -> new Cpf("529.982.247-255"));
		esperarErro("CPF com todos os digitos iguais", CpfException.class, () -> new Cpf("111.111.111-11"));
		esperarErro("CPF com 1o digito verificador errado", CpfException.class, () -> new Cpf("529.982.247-35"));
		esperarErro("CPF com 2o digito verificador errado", CpfException.class, () -> new Cpf("529.982.247-26"));
		esperarErro("CPF com letras", CpfException.class, () -> new Cpf("ABC.DEF.GHI-JK"));
	}

	private static void testarCnpj() throws Exception {

		titulo("CNPJ");

		verificar("CNPJ numerico valido", new Cnpj("11.222.333/0001-81").getNumero().equals("11222333000181"));
		verificar("CNPJ sem mascara formatado no toString",
				new Cnpj("11222333000181").toString().equals("11.222.333/0001-81"));
		verificar("CNPJ alfanumerico valido (jul/2026)",
				new Cnpj("12.ABC.345/01DE-35").getNumero().equals("12ABC34501DE35"));
		verificar("CNPJ alfanumerico em minusculas", new Cnpj("12.abc.345/01de-35").getNumero().equals("12ABC34501DE35"));

		esperarErro("CNPJ vazio", CnpjException.class, () -> new Cnpj(""));
		esperarErro("CNPJ nulo", CnpjException.class, () -> new Cnpj(null));
		esperarErro("CNPJ com menos de 14 caracteres", CnpjException.class, () -> new Cnpj("11.222.333/0001"));
		esperarErro("CNPJ com todos os caracteres iguais", CnpjException.class, () -> new Cnpj("00.000.000/0000-00"));
		esperarErro("CNPJ com digito verificador errado", CnpjException.class, () -> new Cnpj("11.222.333/0001-82"));
		esperarErro("CNPJ alfanumerico com digito errado", CnpjException.class, () -> new Cnpj("12.ABC.345/01DE-36"));
		esperarErro("CNPJ com letra no digito verificador", CnpjException.class, () -> new Cnpj("12.ABC.345/01DE-3A"));
	}

	private static void testarEmail() throws Exception {

		titulo("E-mail");

		verificar("E-mail valido", new Email("maria.silva@exemplo.com").getEndereco().equals("maria.silva@exemplo.com"));
		verificar("E-mail guardado em minusculas e sem espacos",
				new Email("  Contato@Empresa.COM.BR ").getEndereco().equals("contato@empresa.com.br"));

		esperarErro("E-mail vazio", EmailException.class, () -> new Email(""));
		esperarErro("E-mail sem @", EmailException.class, () -> new Email("maria.silva"));
		esperarErro("E-mail sem dominio", EmailException.class, () -> new Email("maria@"));
		esperarErro("E-mail sem extensao (.com)", EmailException.class, () -> new Email("maria@gmail"));
		esperarErro("E-mail com espaco no meio", EmailException.class, () -> new Email("maria silva@exemplo.com"));
	}

	private static void testarDataUtil() {

		titulo("Datas (dd/mm/aaaa)");

		verificar("Converte texto em data", DataUtil.parse("10/03/2025").equals(LocalDate.of(2025, 3, 10)));
		verificar("Converte data em texto", DataUtil.format(LocalDate.of(2025, 3, 10)).equals("10/03/2025"));
		verificar("Aceita 29/02 em ano bissexto", DataUtil.parse("29/02/2024").equals(LocalDate.of(2024, 2, 29)));

		esperarErro("Recusa 31/02 (data inexistente)", DateTimeParseException.class, () -> DataUtil.parse("31/02/2025"));
		esperarErro("Recusa 29/02 em ano nao bissexto", DateTimeParseException.class, () -> DataUtil.parse("29/02/2025"));
		esperarErro("Recusa formato americano", DateTimeParseException.class, () -> DataUtil.parse("2025-03-10"));
		esperarErro("Recusa texto vazio", DateTimeParseException.class, () -> DataUtil.parse(""));
	}

	private static void testarTribunal() throws Exception {

		titulo("Tribunal");

		Tribunal tribunal = new Tribunal("TRT1", "Tribunal Regional do Trabalho", "1a Regional");

		verificar("Tribunal valido", tribunal.getSigla().equals("TRT1")
				&& tribunal.getDescricao().equals("Tribunal Regional do Trabalho")
				&& tribunal.getSecao().equals("1a Regional"));

		esperarErro("Tribunal sem sigla", TribunalException.class,
				() -> new Tribunal("", "Tribunal Regional do Trabalho", "1a Regional"));
		esperarErro("Tribunal sem descricao", TribunalException.class,
				() -> new Tribunal("TRT1", "", "1a Regional"));
		esperarErro("Tribunal sem secao", TribunalException.class,
				() -> new Tribunal("TRT1", "Tribunal Regional do Trabalho", ""));
		esperarErro("Tribunal com campo nulo", TribunalException.class,
				() -> new Tribunal(null, "Tribunal Regional do Trabalho", "1a Regional"));
	}

	private static void testarPessoaFisica() throws Exception {

		titulo("Pessoa Fisica");

		PessoaFisica pessoaFisica = new PessoaFisica("Maria Silva", new Email("maria@exemplo.com"), "(21) 99999-1111",
				new Cpf("529.982.247-25"));

		verificar("Pessoa fisica valida", pessoaFisica.getNome().equals("Maria Silva"));
		verificar("getCadastroRF devolve o CPF", pessoaFisica.getCadastroRF().equals("529.982.247-25"));
		verificar("Pessoa fisica e uma Pessoa (heranca)", pessoaFisica instanceof Pessoa);

		esperarSucesso("E-mail e telefone sao opcionais",
				() -> new PessoaFisica("Joao Souza", null, null, new Cpf("252.955.473-02")));

		esperarErro("Pessoa fisica sem nome", PessoaException.class,
				() -> new PessoaFisica("", null, null, new Cpf("252.955.473-02")));
		esperarErro("Pessoa fisica sem CPF", PessoaException.class,
				() -> new PessoaFisica("Joao Souza", null, null, null));
		esperarErro("Alterar nome para vazio", PessoaException.class, () -> pessoaFisica.setNome(""));

		pessoaFisica.setTelefone("(21) 98888-0000");
		verificar("Telefone pode ser alterado", pessoaFisica.getTelefone().equals("(21) 98888-0000"));
	}

	private static void testarPessoaJuridica() throws Exception {

		titulo("Pessoa Juridica");

		PessoaFisica preposto = new PessoaFisica("Carlos Lima", null, null, new Cpf("788.901.524-00"));

		PessoaJuridica pessoaJuridica = new PessoaJuridica("Empresa XYZ Ltda", null, null,
				new Cnpj("11.222.333/0001-81"), preposto);

		verificar("Pessoa juridica valida com preposto", pessoaJuridica.getPreposto() == preposto);
		verificar("getCadastroRF devolve o CNPJ", pessoaJuridica.getCadastroRF().equals("11.222.333/0001-81"));
		verificar("Pessoa juridica e uma Pessoa (heranca)", pessoaJuridica instanceof Pessoa);

		esperarErro("Pessoa juridica sem preposto", PessoaException.class,
				() -> new PessoaJuridica("Empresa XYZ Ltda", null, null, new Cnpj("11.222.333/0001-81"), null));
		esperarErro("Pessoa juridica sem CNPJ", PessoaException.class,
				() -> new PessoaJuridica("Empresa XYZ Ltda", null, null, null, preposto));
		esperarErro("Pessoa juridica sem nome", PessoaException.class,
				() -> new PessoaJuridica("", null, null, new Cnpj("11.222.333/0001-81"), preposto));
		esperarErro("Trocar preposto por nulo", PessoaException.class, () -> pessoaJuridica.setPreposto(null));
	}

	private static void testarAdvogado() throws Exception {

		titulo("Advogado");

		Advogado advogado = new Advogado("Ana Costa", null, null, new Cpf("699.197.341-60"), " rj123456 ");

		verificar("Advogado valido", advogado.getNome().equals("Ana Costa"));
		verificar("Registro da OAB guardado em maiusculas e sem espacos", advogado.getRegistro().equals("RJ123456"));
		verificar("Advogado e uma Pessoa Fisica (heranca)", advogado instanceof PessoaFisica);
		verificar("getCadastroRF do advogado devolve o CPF", advogado.getCadastroRF().equals("699.197.341-60"));

		esperarErro("Advogado sem registro", PessoaException.class,
				() -> new Advogado("Pedro Alves", null, null, new Cpf("798.909.402-99"), ""));
		esperarErro("Advogado com CPF invalido", CpfException.class,
				() -> new Advogado("Pedro Alves", null, null, new Cpf("798.909.402-90"), "RJ999"));
	}

	private static void testarProcesso() throws Exception {

		titulo("Processo");

		Tribunal tribunal = new Tribunal("TRT1", "Tribunal Regional do Trabalho", "1a Regional");
		PessoaFisica cliente = new PessoaFisica("Maria Silva", null, null, new Cpf("529.982.247-25"));
		PessoaFisica outra = new PessoaFisica("Joao Souza", null, null, new Cpf("252.955.473-02"));
		LocalDate abertura = LocalDate.of(2025, 3, 10);

		Processo processo = new Processo("0001", abertura, EFaseProcesso.INICIAL, tribunal, cliente, outra);

		verificar("Processo valido", processo.getNumero().equals("0001") && processo.getFase() == EFaseProcesso.INICIAL);
		verificar("Processo novo sem audiencias", processo.getAudiencias().isEmpty());
		verificar("Processo novo sem custas e total zero", processo.getCustas().isEmpty() && processo.getTotalCustas() == 0);
		verificar("toString identifica processo, partes e tribunal", processo.toString().contains("0001")
				&& processo.toString().contains("Maria Silva") && processo.toString().contains("Joao Souza")
				&& processo.toString().contains("TRT1"));

		esperarSucesso("Processo com abertura hoje",
				() -> new Processo("0002", LocalDate.now(), EFaseProcesso.INICIAL, tribunal, cliente, outra));

		esperarErro("Processo sem numero", ProcessoException.class,
				() -> new Processo("", abertura, EFaseProcesso.INICIAL, tribunal, cliente, outra));
		esperarErro("Processo sem data de abertura", ProcessoException.class,
				() -> new Processo("0003", null, EFaseProcesso.INICIAL, tribunal, cliente, outra));
		esperarErro("Processo com abertura no futuro", ProcessoException.class,
				() -> new Processo("0003", LocalDate.now().plusDays(1), EFaseProcesso.INICIAL, tribunal, cliente, outra));
		esperarErro("Processo sem fase", ProcessoException.class,
				() -> new Processo("0003", abertura, null, tribunal, cliente, outra));
		esperarErro("Processo sem tribunal", ProcessoException.class,
				() -> new Processo("0003", abertura, EFaseProcesso.INICIAL, null, cliente, outra));
		esperarErro("Processo sem cliente", ProcessoException.class,
				() -> new Processo("0003", abertura, EFaseProcesso.INICIAL, tribunal, null, outra));
		esperarErro("Processo sem parte contraria", ProcessoException.class,
				() -> new Processo("0003", abertura, EFaseProcesso.INICIAL, tribunal, cliente, null));
		esperarErro("Cliente igual a parte contraria", ProcessoException.class,
				() -> new Processo("0003", abertura, EFaseProcesso.INICIAL, tribunal, cliente, cliente));

		processo.setFase(EFaseProcesso.RECURSO);
		verificar("Fase pode ser alterada", processo.getFase() == EFaseProcesso.RECURSO);

		esperarErro("Alterar fase para nula", ProcessoException.class, () -> processo.setFase(null));

		// tribunal, cliente e parte contraria sao readonly: definidos so na criacao do processo
		verificar("Processo guarda o tribunal, o cliente e a parte contraria informados",
				processo.getTribunal() == tribunal && processo.getCliente() == cliente
				&& processo.getParteContraria() == outra);
	}

	private static void testarAudiencia() throws Exception {

		titulo("Audiencia");

		Processo processo = criarProcesso();
		Advogado advogado = new Advogado("Ana Costa", null, null, new Cpf("699.197.341-60"), "RJ123456");

		processo.addAudiencia(LocalDate.of(2025, 5, 20), "Tentativa de conciliacao sem acordo", advogado);
		processo.addAudiencia(LocalDate.of(2025, 8, 14), "Juntar documentos em 15 dias", advogado);

		verificar("Processo guarda o historico de audiencias", processo.getAudiencias().size() == 2);
		verificar("Audiencia mostra data, advogado e recomendacao",
				processo.getAudiencias().get(0).contains("20/05/2025")
				&& processo.getAudiencias().get(0).contains("Ana Costa")
				&& processo.getAudiencias().get(0).contains("conciliacao"));

		esperarSucesso("Audiencia no mesmo dia da abertura",
				() -> processo.addAudiencia(LocalDate.of(2025, 3, 10), "Despacho inicial", advogado));

		esperarErro("Audiencia antes da abertura do processo", AudienciaException.class,
				() -> processo.addAudiencia(LocalDate.of(2025, 1, 5), "Invalida", advogado));
		esperarErro("Audiencia sem data", AudienciaException.class,
				() -> processo.addAudiencia(null, "Invalida", advogado));
		esperarErro("Audiencia sem recomendacao", AudienciaException.class,
				() -> processo.addAudiencia(LocalDate.of(2025, 6, 1), "", advogado));
		esperarErro("Audiencia sem advogado", AudienciaException.class,
				() -> processo.addAudiencia(LocalDate.of(2025, 6, 1), "Invalida", null));

		verificar("Audiencias recusadas nao entram no historico", processo.getAudiencias().size() == 3);
	}

	private static void testarDespesa() throws Exception {

		titulo("Despesas (custas e honorarios)");

		Processo processo = criarProcesso();
		Advogado advogado = new Advogado("Ana Costa", null, null, new Cpf("699.197.341-60"), "RJ123456");

		processo.addCusta(LocalDate.of(2025, 3, 10), "Copias e autenticacoes", 45.90);
		processo.addCusta(LocalDate.of(2025, 5, 20), "Viagem para audiencia", 230.00);
		processo.addHonorarios(LocalDate.of(2025, 8, 14), advogado, 1500.00);

		verificar("Custas lancadas no processo", processo.getCustas().size() == 3);
		verificar("Honorarios lancados como despesa com nome e OAB do advogado",
				processo.getCustas().get(2).contains("Honorários") && processo.getCustas().get(2).contains("RJ123456"));
		verificar("Total das custas (45,90 + 230,00 + 1500,00 = 1775,90)",
				Math.abs(processo.getTotalCustas() - 1775.90) < 0.001);

		esperarErro("Custa com valor zero", DespesaException.class,
				() -> processo.addCusta(LocalDate.of(2025, 6, 1), "Invalida", 0));
		esperarErro("Custa com valor negativo", DespesaException.class,
				() -> processo.addCusta(LocalDate.of(2025, 6, 1), "Invalida", -10));
		esperarErro("Custa com valor que nao e numero (NaN)", DespesaException.class,
				() -> processo.addCusta(LocalDate.of(2025, 6, 1), "Invalida", Double.NaN));
		esperarErro("Custa com valor infinito", DespesaException.class,
				() -> processo.addCusta(LocalDate.of(2025, 6, 1), "Invalida", Double.POSITIVE_INFINITY));
		esperarErro("Custa sem descricao", DespesaException.class,
				() -> processo.addCusta(LocalDate.of(2025, 6, 1), "", 10));
		esperarErro("Custa sem data", DespesaException.class,
				() -> processo.addCusta(null, "Invalida", 10));
		esperarErro("Honorarios sem advogado", DespesaException.class,
				() -> processo.addHonorarios(LocalDate.of(2025, 6, 1), null, 500));

		verificar("Despesas recusadas nao alteram o total", Math.abs(processo.getTotalCustas() - 1775.90) < 0.001);
	}

	private static Processo criarProcesso() throws Exception {

		Tribunal tribunal = new Tribunal("TRT1", "Tribunal Regional do Trabalho", "1a Regional");
		PessoaFisica cliente = new PessoaFisica("Maria Silva", null, null, new Cpf("529.982.247-25"));
		PessoaFisica parteContraria = new PessoaFisica("Joao Souza", null, null, new Cpf("252.955.473-02"));

		return new Processo("0001", LocalDate.of(2025, 3, 10), EFaseProcesso.INICIAL, tribunal, cliente,
				parteContraria);
	}

	// ---------------------------------------------------------------------------------------
	// camada controller (como as telas usam o sistema)
	// ---------------------------------------------------------------------------------------

	private static void testarTribunalController() {

		titulo("Cadastro de Tribunal (controller)");

		TribunalController tribunalController = MainController.getTribunalController();

		esperarSucesso("Cadastrar TRT1",
				() -> tribunalController.addTribunal(new TribunalDto("TRT1", "Tribunal Regional do Trabalho", "1a Regional")));
		esperarSucesso("Cadastrar TJRJ",
				() -> tribunalController.addTribunal(new TribunalDto("TJRJ", "Tribunal de Justica", "Rio de Janeiro")));

		esperarErro("Cadastrar sigla repetida", TribunalException.class,
				() -> tribunalController.addTribunal(new TribunalDto("TRT1", "Outro", "Outra")));
		esperarErro("Cadastrar tribunal sem secao", TribunalException.class,
				() -> tribunalController.addTribunal(new TribunalDto("TRT2", "Tribunal Regional do Trabalho", "")));

		TribunalDto tribunalDto = tribunalController.getTribunalDtoBySigla("TRT1");

		verificar("Buscar tribunal cadastrado", tribunalDto != null && tribunalDto.getDescricao().equals("Tribunal Regional do Trabalho"));
		verificar("Buscar tribunal inexistente devolve null", tribunalController.getTribunalDtoBySigla("TRT9") == null);
		verificar("Tribunal recusado nao foi cadastrado", tribunalController.getTribunalDtoBySigla("TRT2") == null);

		List<TribunalDto> tribunalDtoList = tribunalController.getTribunalDtoList();

		verificar("Listar tribunais devolve os 2 cadastrados", tribunalDtoList.size() == 2);
		verificar("Lista de tribunais vem em ordem de sigla (TJRJ, TRT1)",
				tribunalDtoList.get(0).getSigla().equals("TJRJ") && tribunalDtoList.get(1).getSigla().equals("TRT1"));
	}

	private static void testarPessoaController() {

		titulo("Cadastro de Pessoas (controller)");

		PessoaController pessoaController = MainController.getPessoaController();

		// pessoa fisica
		esperarSucesso("Cadastrar pessoa fisica Maria",
				() -> pessoaController.addPessoaFisica(
						new PessoaFisicaDto("Maria Silva", "maria@exemplo.com", "(21) 99999-1111", "529.982.247-25")));
		esperarSucesso("Cadastrar pessoa fisica Carlos (sem e-mail e telefone)",
				() -> pessoaController.addPessoaFisica(new PessoaFisicaDto("Carlos Lima", "", "", "788.901.524-00")));

		esperarErro("CPF repetido", PessoaException.class,
				() -> pessoaController.addPessoaFisica(new PessoaFisicaDto("Outra Maria", "", "", "529.982.247-25")));
		esperarErro("CPF repetido digitado sem mascara", PessoaException.class,
				() -> pessoaController.addPessoaFisica(new PessoaFisicaDto("Outra Maria", "", "", "52998224725")));
		esperarErro("CPF invalido", CpfException.class,
				() -> pessoaController.addPessoaFisica(new PessoaFisicaDto("Joao", "", "", "123.456.789-00")));
		esperarErro("E-mail invalido", EmailException.class,
				() -> pessoaController.addPessoaFisica(new PessoaFisicaDto("Joao", "joao@", "", "252.955.473-02")));
		esperarErro("Pessoa fisica sem nome", PessoaException.class,
				() -> pessoaController.addPessoaFisica(new PessoaFisicaDto("", "", "", "252.955.473-02")));

		PessoaFisicaDto pessoaFisicaDto = pessoaController.getPessoaFisicaDtoByCpf("52998224725");

		verificar("Buscar pessoa fisica (sem mascara) devolve dados formatados", pessoaFisicaDto != null
				&& pessoaFisicaDto.getNome().equals("Maria Silva") && pessoaFisicaDto.getCpf().equals("529.982.247-25")
				&& pessoaFisicaDto.getEmail().equals("maria@exemplo.com"));
		verificar("Buscar pessoa fisica inexistente devolve null",
				pessoaController.getPessoaFisicaDtoByCpf("252.955.473-02") == null);

		// pessoa juridica
		esperarErro("Pessoa juridica sem preposto", PessoaException.class,
				() -> pessoaController.addPessoaJuridica(
						new PessoaJuridicaDto("Empresa XYZ Ltda", "", "", "11.222.333/0001-81", "")));
		esperarErro("Pessoa juridica com preposto nao cadastrado", PessoaException.class,
				() -> pessoaController.addPessoaJuridica(
						new PessoaJuridicaDto("Empresa XYZ Ltda", "", "", "11.222.333/0001-81", "252.955.473-02")));
		esperarErro("Pessoa juridica com CNPJ invalido", CnpjException.class,
				() -> pessoaController.addPessoaJuridica(
						new PessoaJuridicaDto("Empresa XYZ Ltda", "", "", "11.222.333/0001-82", "788.901.524-00")));

		esperarSucesso("Cadastrar pessoa juridica Empresa XYZ (preposto Carlos)",
				() -> pessoaController.addPessoaJuridica(new PessoaJuridicaDto("Empresa XYZ Ltda", "contato@xyz.com.br",
						"(21) 3333-4444", "11.222.333/0001-81", "788.901.524-00")));
		esperarSucesso("Cadastrar pessoa juridica com CNPJ alfanumerico",
				() -> pessoaController.addPessoaJuridica(
						new PessoaJuridicaDto("Empresa Nova S.A.", "", "", "12.ABC.345/01DE-35", "788.901.524-00")));

		esperarErro("CNPJ repetido", PessoaException.class,
				() -> pessoaController.addPessoaJuridica(
						new PessoaJuridicaDto("Outra", "", "", "11222333000181", "788.901.524-00")));
		esperarErro("Preposto nao pode ser pessoa juridica", PessoaException.class,
				() -> pessoaController.addPessoaJuridica(
						new PessoaJuridicaDto("Filial", "", "", "45.321.987/0001-84", "11.222.333/0001-81")));

		PessoaJuridicaDto pessoaJuridicaDto = pessoaController.getPessoaJuridicaDtoByCnpj("11.222.333/0001-81");

		verificar("Buscar pessoa juridica devolve o preposto", pessoaJuridicaDto != null
				&& pessoaJuridicaDto.getCpfPreposto().equals("788.901.524-00"));
		verificar("Buscar CPF como pessoa juridica devolve null",
				pessoaController.getPessoaJuridicaDtoByCnpj("529.982.247-25") == null);

		// advogado
		esperarSucesso("Cadastrar advogada Ana",
				() -> pessoaController.addAdvogado(
						new AdvogadoDto("Ana Costa", "ana@adv.com.br", "", "699.197.341-60", "RJ123456")));

		esperarErro("Advogado com registro da OAB repetido (maiuscula/minuscula)", PessoaException.class,
				() -> pessoaController.addAdvogado(new AdvogadoDto("Pedro Alves", "", "", "798.909.402-99", "rj123456")));
		esperarErro("Advogado com CPF ja cadastrado como pessoa fisica", PessoaException.class,
				() -> pessoaController.addAdvogado(new AdvogadoDto("Maria Silva", "", "", "529.982.247-25", "RJ777")));
		esperarErro("Advogado sem registro", PessoaException.class,
				() -> pessoaController.addAdvogado(new AdvogadoDto("Pedro Alves", "", "", "798.909.402-99", "")));

		verificar("Buscar advogado cadastrado",
				pessoaController.getAdvogadoDtoByCpf("699.197.341-60") != null
				&& pessoaController.getAdvogadoDtoByCpf("699.197.341-60").getRegistro().equals("RJ123456"));
		verificar("Advogado tambem e encontrado como pessoa fisica",
				pessoaController.getPessoaFisicaDtoByCpf("699.197.341-60") != null);
		verificar("Pessoa fisica comum nao e encontrada como advogado",
				pessoaController.getAdvogadoDtoByCpf("529.982.247-25") == null);

		// listagens
		verificar("Listar pessoas fisicas (Maria, Carlos e a advogada Ana)",
				pessoaController.getPessoaFisicaDtoList().size() == 3);
		verificar("Listar pessoas juridicas (Empresa XYZ e Empresa Nova)",
				pessoaController.getPessoaJuridicaDtoList().size() == 2);
		verificar("Listar advogados (somente a Ana)", pessoaController.getAdvogadoDtoList().size() == 1
				&& pessoaController.getAdvogadoDtoList().get(0).getRegistro().equals("RJ123456"));
		verificar("Lista de pessoas juridicas nao mistura pessoa fisica",
				pessoaController.getPessoaJuridicaDtoList().get(0).getCnpj().contains("/"));

		List<PessoaDto> pessoaDtoList = pessoaController.getPessoaDtoList();
		List<String> cadastros = new ArrayList<>();
		for (PessoaDto pessoaDto : pessoaDtoList)
			cadastros.add(pessoaDto.getCadastroRF());

		verificar("Listar todas as pessoas (3 fisicas + 2 juridicas)", pessoaDtoList.size() == 5);
		verificar("getCadastroRF do DTO devolve CPF ou CNPJ conforme o tipo (polimorfismo)",
				cadastros.contains("529.982.247-25") && cadastros.contains("11.222.333/0001-81"));
	}

	private static void testarProcessoController() throws Exception {

		titulo("Processos, audiencias e despesas (controller)");

		ProcessoController processoController = MainController.getProcessoController();

		String numero1 = "0100234-56.2025.5.01.0001";
		String numero2 = "0200555-11.2024.5.01.0002";

		esperarSucesso("Cadastrar processo 1 (cliente Maria x Empresa XYZ)",
				() -> processoController.addProcesso(new ProcessoDto(numero1, LocalDate.of(2025, 3, 10),
						EFaseProcesso.INICIAL, "TRT1", "529.982.247-25", "11.222.333/0001-81")));

		// regra do enunciado: a mesma pessoa pode ser cliente em um processo e parte contraria em outro
		esperarSucesso("Cadastrar processo 2 com os papeis invertidos (cliente Empresa XYZ x Maria)",
				() -> processoController.addProcesso(new ProcessoDto(numero2, LocalDate.of(2024, 7, 1),
						EFaseProcesso.RECURSO, "TJRJ", "11222333000181", "52998224725")));

		esperarErro("Numero de processo repetido", ProcessoException.class,
				() -> processoController.addProcesso(new ProcessoDto(numero1, LocalDate.of(2025, 3, 10),
						EFaseProcesso.INICIAL, "TRT1", "529.982.247-25", "11.222.333/0001-81")));
		esperarErro("Processo com tribunal nao cadastrado", ProcessoException.class,
				() -> processoController.addProcesso(new ProcessoDto("0003", LocalDate.of(2025, 3, 10),
						EFaseProcesso.INICIAL, "STF", "529.982.247-25", "11.222.333/0001-81")));
		esperarErro("Processo com cliente nao cadastrado", ProcessoException.class,
				() -> processoController.addProcesso(new ProcessoDto("0003", LocalDate.of(2025, 3, 10),
						EFaseProcesso.INICIAL, "TRT1", "252.955.473-02", "11.222.333/0001-81")));
		esperarErro("Processo com parte contraria nao cadastrada", ProcessoException.class,
				() -> processoController.addProcesso(new ProcessoDto("0003", LocalDate.of(2025, 3, 10),
						EFaseProcesso.INICIAL, "TRT1", "529.982.247-25", "45.321.987/0001-84")));
		esperarErro("Processo sem tribunal escolhido", ProcessoException.class,
				() -> processoController.addProcesso(new ProcessoDto("0003", LocalDate.of(2025, 3, 10),
						EFaseProcesso.INICIAL, null, "529.982.247-25", "11.222.333/0001-81")));
		esperarErro("Processo sem cliente escolhido", ProcessoException.class,
				() -> processoController.addProcesso(new ProcessoDto("0003", LocalDate.of(2025, 3, 10),
						EFaseProcesso.INICIAL, "TRT1", null, "11.222.333/0001-81")));
		esperarErro("Processo com cliente igual a parte contraria", ProcessoException.class,
				() -> processoController.addProcesso(new ProcessoDto("0003", LocalDate.of(2025, 3, 10),
						EFaseProcesso.INICIAL, "TRT1", "529.982.247-25", "52998224725")));

		ProcessoDto processoDto = processoController.getProcessoDtoByNumero(numero1);

		verificar("Buscar processo cadastrado", processoDto != null && processoDto.getSiglaTribunal().equals("TRT1")
				&& processoDto.getCadastroCliente().equals("529.982.247-25"));
		verificar("Buscar processo inexistente devolve null", processoController.getProcessoDtoByNumero("9999") == null);
		verificar("Processo recusado nao foi cadastrado", processoController.getProcessoDtoByNumero("0003") == null);
		verificar("Listar processos devolve os 2 cadastrados", processoController.getProcessoDtoList().size() == 2);

		// fase
		esperarSucesso("Alterar fase do processo 1 para INSTRUCAO",
				() -> processoController.alterarFase(numero1, EFaseProcesso.INSTRUCAO));
		verificar("Fase alterada", processoController.getProcessoDtoByNumero(numero1).getFase() == EFaseProcesso.INSTRUCAO);
		esperarErro("Alterar fase de processo inexistente", ProcessoException.class,
				() -> processoController.alterarFase("9999", EFaseProcesso.DECISAO));

		// audiencias
		esperarSucesso("Registrar audiencia com advogada Ana",
				() -> processoController.addAudiencia(new AudienciaDto(numero1, LocalDate.of(2025, 5, 20),
						"Tentativa de conciliacao sem acordo", "699.197.341-60")));

		esperarErro("Audiencia com pessoa que nao e advogado", ProcessoException.class,
				() -> processoController.addAudiencia(new AudienciaDto(numero1, LocalDate.of(2025, 6, 1),
						"Teste", "529.982.247-25")));
		esperarErro("Audiencia sem processo escolhido", ProcessoException.class,
				() -> processoController.addAudiencia(new AudienciaDto(null, LocalDate.of(2025, 6, 1),
						"Teste", "699.197.341-60")));
		esperarErro("Audiencia sem advogado escolhido", ProcessoException.class,
				() -> processoController.addAudiencia(new AudienciaDto(numero1, LocalDate.of(2025, 6, 1),
						"Teste", null)));
		esperarErro("Audiencia em processo inexistente", ProcessoException.class,
				() -> processoController.addAudiencia(new AudienciaDto("9999", LocalDate.of(2025, 6, 1),
						"Teste", "699.197.341-60")));
		esperarErro("Audiencia antes da abertura", AudienciaException.class,
				() -> processoController.addAudiencia(new AudienciaDto(numero1, LocalDate.of(2024, 1, 1),
						"Teste", "699.197.341-60")));

		verificar("Historico de audiencias do processo 1", processoController.getAudiencias(numero1).size() == 1);
		esperarErro("Listar audiencias de processo inexistente", ProcessoException.class,
				() -> processoController.getAudiencias("9999"));

		// custas e honorarios
		esperarSucesso("Lancar custa (copias)",
				() -> processoController.addCusta(new DespesaDto(numero1, LocalDate.of(2025, 3, 10),
						"Copias e autenticacoes", 45.90)));
		esperarSucesso("Lancar honorarios da advogada Ana",
				() -> processoController.addHonorarios(new HonorariosDto(numero1, LocalDate.of(2025, 5, 20),
						"699.197.341-60", 1500.00)));

		esperarErro("Custa com valor zero", DespesaException.class,
				() -> processoController.addCusta(new DespesaDto(numero1, LocalDate.of(2025, 6, 1), "Teste", 0)));
		esperarErro("Custa em processo inexistente", ProcessoException.class,
				() -> processoController.addCusta(new DespesaDto("9999", LocalDate.of(2025, 6, 1), "Teste", 10)));
		esperarErro("Honorarios para quem nao e advogado", ProcessoException.class,
				() -> processoController.addHonorarios(new HonorariosDto(numero1, LocalDate.of(2025, 6, 1),
						"788.901.524-00", 500)));

		verificar("Listar as despesas do processo 1 (custa + honorarios)",
				processoController.getCustas(numero1).size() == 2);
		verificar("Total das despesas do processo 1 (45,90 + 1500,00)",
				Math.abs(processoController.getTotalCustas(numero1) - 1545.90) < 0.001);
		esperarErro("Honorarios sem advogado escolhido", ProcessoException.class,
				() -> processoController.addHonorarios(new HonorariosDto(numero1, LocalDate.of(2025, 6, 1),
						null, 500)));

		List<String> historico = processoController.getHistorico(numero1);
		String texto = String.join("\n", historico);

		System.out.println("\n  Historico do processo 1:");
		for (String linha : historico)
			System.out.println("  | " + linha);

		verificar("Historico mostra a fase atual", texto.contains("INSTRUCAO"));
		verificar("Historico mostra audiencia", texto.contains("Tentativa de conciliacao"));
		verificar("Historico mostra custas e honorarios", texto.contains("Copias") && texto.contains("Honorários"));
		verificar("Historico mostra o total (45,90 + 1500,00)",
				texto.contains(String.format("%.2f", 1545.90)));

		esperarErro("Historico de processo inexistente", ProcessoException.class,
				() -> processoController.getHistorico("9999"));
	}

	private static void testarPersistencia() {

		titulo("Persistencia (data.bin)");

		verificar("Arquivo data.bin foi gravado", new File("data.bin").exists());

		// recarrega tudo do arquivo, como se o programa tivesse sido fechado e aberto de novo
		MainController.load();

		verificar("Tribunal continua cadastrado apos recarregar",
				MainController.getTribunalController().getTribunalDtoBySigla("TRT1") != null);
		verificar("Listagens continuam completas apos recarregar",
				MainController.getTribunalController().getTribunalDtoList().size() == 2
				&& MainController.getPessoaController().getPessoaFisicaDtoList().size() == 3
				&& MainController.getProcessoController().getProcessoDtoList().size() == 2);
		verificar("Pessoas continuam cadastradas apos recarregar",
				MainController.getPessoaController().getPessoaFisicaDtoByCpf("529.982.247-25") != null
				&& MainController.getPessoaController().getPessoaJuridicaDtoByCnpj("11.222.333/0001-81") != null
				&& MainController.getPessoaController().getAdvogadoDtoByCpf("699.197.341-60") != null);
		verificar("Processo continua com a fase alterada apos recarregar",
				MainController.getProcessoController().getProcessoDtoByNumero("0100234-56.2025.5.01.0001")
						.getFase() == EFaseProcesso.INSTRUCAO);

		try {
			verificar("Audiencias continuam no historico apos recarregar",
					MainController.getProcessoController().getAudiencias("0100234-56.2025.5.01.0001").size() == 1);
		} catch (ProcessoException e) {
			verificar("Audiencias continuam no historico apos recarregar", false);
		}
	}

	private static void testarArquivoDanificado() throws Exception {

		titulo("Arquivo de dados danificado");

		byte[] danificado = "isto nao e um data.bin".getBytes();
		Files.write(Paths.get("data.bin"), danificado);

		esperarErro("Nao abre o sistema vazio quando o data.bin esta danificado", PersistenciaException.class,
				() -> MainController.load());
		verificar("O arquivo danificado nao e alterado",
				Arrays.equals(danificado, Files.readAllBytes(Paths.get("data.bin"))));
	}

}
