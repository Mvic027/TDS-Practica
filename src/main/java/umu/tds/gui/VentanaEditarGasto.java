package umu.tds.gui;

import java.time.LocalDate;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import umu.tds.controlador.GestorGastos;
import umu.tds.dominio.Categoria;
import umu.tds.dominio.Gasto;

public class VentanaEditarGasto {
	private final GestorGastos gestor = GestorGastos.getUnicaInstancia();
	private final Gasto gasto;

	public VentanaEditarGasto(Gasto gasto) {
		this.gasto = gasto;
	}

	public void mostrar() {
		Stage ventana = new Stage();

		TextField campoConcepto = new TextField(gasto.getConcepto());
		TextField campoCuantia = new TextField(String.valueOf(gasto.getCuantia()));
		DatePicker selectorFecha = new DatePicker(gasto.getFecha());

		ComboBox<Categoria> comboCategoria = new ComboBox<>();
		comboCategoria.getItems().setAll(gestor.obtenerCategorias());
		comboCategoria.setValue(gasto.getCategoria());

		Button botonGuardar = new Button("Guardar");
		botonGuardar.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);

		GridPane rejilla = new GridPane();
		rejilla.setHgap(10);
		rejilla.setVgap(10);
		rejilla.setPadding(new Insets(15));

		rejilla.add(new Label("Concepto"), 0, 0);
		rejilla.add(campoConcepto, 1, 0);
		rejilla.add(new Label("Cuantía"), 0, 1);
		rejilla.add(campoCuantia, 1, 1);
		rejilla.add(new Label("Fecha"), 0, 2);
		rejilla.add(selectorFecha, 1, 2);
		rejilla.add(new Label("Categoría"), 0, 3);
		rejilla.add(comboCategoria, 1, 3);
		rejilla.add(botonGuardar, 1, 4);

		botonGuardar.setOnAction(e -> {
			try {
				Categoria categoria = comboCategoria.getValue();
				if (categoria == null) {
					Avisos.mostrarError("Elige una categoría.");
					return;
				}
				String concepto = campoConcepto.getText();
				double cuantia = Double.parseDouble(campoCuantia.getText().replace(',', '.'));
				LocalDate fecha = selectorFecha.getValue();

				gestor.modificarGasto(gasto.getId(), concepto, cuantia, fecha, categoria);
				ventana.close();
			} catch (NumberFormatException ex) {
				Avisos.mostrarError("La cuantía debe ser un número, por ejemplo 12.5");
			} catch (IllegalArgumentException ex) {
				Avisos.mostrarError(ex.getMessage());
			}
		});

		ventana.initModality(Modality.APPLICATION_MODAL);
		ventana.setScene(new Scene(rejilla, 400, 280));
		ventana.setTitle("Modificar gasto");
		ventana.showAndWait();
	}
}