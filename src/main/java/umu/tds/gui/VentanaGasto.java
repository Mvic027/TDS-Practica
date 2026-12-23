package umu.tds.gui;

import java.time.LocalDate;
import java.util.Optional;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import umu.tds.controlador.GestorGastos;
import umu.tds.dominio.Categoria;

public class VentanaGasto extends Application {
	private final GestorGastos gestor = GestorGastos.getUnicaInstancia();

	@Override
	public void start(Stage stage) throws Exception {
		TextField campoConcepto = new TextField();
		TextField campoCuantia = new TextField();

		DatePicker selectorFecha = new DatePicker(LocalDate.now());

		ComboBox<Categoria> comboCategoria = new ComboBox<>();
		comboCategoria.getItems().setAll(gestor.obtenerCategorias());

		Button botonAdd = new Button("Añadir");
		Button botonList = new Button("Listar Gastos");
		Button botonNuevaCategoria = new Button("Nueva categoría");
		botonList.setMinWidth(Region.USE_PREF_SIZE);
		botonNuevaCategoria.setMinWidth(Region.USE_PREF_SIZE);

		Label etiquetaResultado = new Label();
		etiquetaResultado.setPadding(new Insets(0, 15, 15, 15));

		GridPane rejilla = new GridPane();

		rejilla.setHgap(10);
		rejilla.setVgap(10);
		rejilla.setPadding(new Insets(15));

		rejilla.add(new Label("Concepto"), 0, 0);
		rejilla.add(campoConcepto, 1, 0);
		rejilla.add(new Label("Cuantia"), 0, 1);
		rejilla.add(campoCuantia, 1, 1);
		rejilla.add(new Label("Fecha"), 0, 2);
		rejilla.add(selectorFecha, 1, 2);
		rejilla.add(new Label("Categoria"), 0, 3);
		rejilla.add(comboCategoria, 1, 3);
		rejilla.add(botonAdd, 1, 4);
		rejilla.add(botonList, 0, 4);
		rejilla.add(botonNuevaCategoria, 2, 3);

		botonAdd.setOnAction(e -> {
			try {
				Categoria categoria = comboCategoria.getValue();
				if (categoria == null) {
					Avisos.mostrarError("Elige una categoría.");
					return;
				}
				String concepto = campoConcepto.getText();
				double cuantia = Double.parseDouble(campoCuantia.getText().replace(',', '.'));
				LocalDate fecha = selectorFecha.getValue();

				gestor.anadirGasto(concepto, cuantia, fecha, categoria);

				campoConcepto.setText("");
				campoCuantia.setText("");
				selectorFecha.setValue(LocalDate.now());
				comboCategoria.setValue(null);
			} catch (NumberFormatException ex) {
				Avisos.mostrarError("La cuantía debe ser un número, por ejemplo 12.5");
			} catch (IllegalArgumentException ex) {
				Avisos.mostrarError(ex.getMessage());
			}
		});
		
		botonNuevaCategoria.setOnAction(e -> {
			TextInputDialog dialogo = new TextInputDialog();
			dialogo.setTitle("Nueva categoría");
			dialogo.setHeaderText(null);
			dialogo.setContentText("Nombre:");

			Optional<String> resultado = dialogo.showAndWait();
			resultado.ifPresent(nombre -> {
				try {
					Categoria nueva = gestor.anadirCategoria(nombre);
					comboCategoria.getItems().setAll(gestor.obtenerCategorias());
					comboCategoria.setValue(nueva);
				} catch (IllegalArgumentException ex) {
					Avisos.mostrarError(ex.getMessage());
				}
			});
		});

		botonList.setOnAction(e -> new VentanaListaGastos().mostrar());

		VBox raiz = new VBox(10, rejilla, etiquetaResultado);
		stage.setScene(new Scene(raiz, 400, 300));
		stage.setTitle("Añadir Gasto");
		stage.show();
	}

}
