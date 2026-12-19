package processo.main;

import java.awt.EventQueue;

import javax.swing.JOptionPane;

import processo.controller.MainController;
import processo.exception.PersistenciaException;
import processo.view.MenuView;

public class Main {

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {

		// erros que nenhuma tela tratou, como falha ao gravar o arquivo de dados
		Thread.setDefaultUncaughtExceptionHandler((thread, e) -> {
			e.printStackTrace();
			JOptionPane.showMessageDialog(null, "Erro inesperado: " + e.getMessage());
		});

		EventQueue.invokeLater(new Runnable() {

			public void run() {

				try {
					MainController.load();

				} catch (PersistenciaException e) {
					e.printStackTrace();
					JOptionPane.showMessageDialog(null, e.getMessage()
							+ "\nO arquivo não foi alterado. Para começar do zero, mude o nome dele e abra o programa de novo.");
					return;
				}

				MenuView frame = new MenuView();
				frame.setVisible(true);
			}

		});
	}

}
