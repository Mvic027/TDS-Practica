package umu.tds.gui;

import javafx.scene.control.Alert;

public class Avisos {

	private Avisos() {
	}

	public static void mostrarError(String mensaje) {
		Alert alerta = new Alert(Alert.AlertType.ERROR);
		alerta.setTitle("Error");
		alerta.setHeaderText(null);
		alerta.setContentText(mensaje);
		alerta.showAndWait();
	}
}