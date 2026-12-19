package processo.view;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class MenuView extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	public MenuView() {
		initialize();
	}

	private void initialize() {

		setTitle("Escritório de Advocacia");

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 260);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPane);
		contentPane.setLayout(null);

		JButton btnTribunal = new JButton("Tribunal");
		btnTribunal.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionTribunal();
			}
		});
		btnTribunal.setBounds(36, 26, 201, 29);
		contentPane.add(btnTribunal);

		JButton btnPessoaFisica = new JButton("Pessoa Física");
		btnPessoaFisica.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionPessoaFisica();
			}
		});
		btnPessoaFisica.setBounds(36, 60, 201, 29);
		contentPane.add(btnPessoaFisica);

		JButton btnPessoaJuridica = new JButton("Pessoa Jurídica");
		btnPessoaJuridica.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionPessoaJuridica();
			}
		});
		btnPessoaJuridica.setBounds(36, 94, 201, 29);
		contentPane.add(btnPessoaJuridica);

		JButton btnAdvogado = new JButton("Advogado");
		btnAdvogado.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionAdvogado();
			}
		});
		btnAdvogado.setBounds(36, 128, 201, 29);
		contentPane.add(btnAdvogado);

		JButton btnProcesso = new JButton("Processo");
		btnProcesso.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionProcesso();
			}
		});
		btnProcesso.setBounds(36, 162, 201, 29);
		contentPane.add(btnProcesso);

	}

	protected void actionTribunal() {
		TribunalView frame = new TribunalView();
		frame.setVisible(true);
	}

	protected void actionPessoaFisica() {
		PessoaFisicaView frame = new PessoaFisicaView();
		frame.setVisible(true);
	}

	protected void actionPessoaJuridica() {
		PessoaJuridicaView frame = new PessoaJuridicaView();
		frame.setVisible(true);
	}

	protected void actionAdvogado() {
		AdvogadoView frame = new AdvogadoView();
		frame.setVisible(true);
	}

	protected void actionProcesso() {
		ProcessoView frame = new ProcessoView();
		frame.setVisible(true);
	}

}
