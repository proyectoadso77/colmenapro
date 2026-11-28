package com.colmenapro.service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Footer;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.PageMargin;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.util.IOUtils;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;

/**
 * Plantilla de Excel con la identidad de ColmenaPro, compartida por los reportes
 * de lotes, cosechas y revisiones. Usa Apache POI: XSSFWorkbook es el libro .xlsx,
 * XSSFSheet la hoja, Row cada fila y Cell cada celda.
 *
 * <p>Se crea una plantilla nueva por cada descarga (no es un bean de Spring) y se
 * usa en este orden:</p>
 * <ol>
 *   <li>{@link #encabezado(String, String, String)}: logo, título, "Generado el..." y filtros.</li>
 *   <li>{@link #fila()} por cada dato, o {@link #sinDatos(String)} si no hay.</li>
 *   <li>{@link #total(int, String, String)} para la fila de totales (opcional).</li>
 *   <li>{@link #escribir(OutputStream)}: anchos, inmovilizar, autofiltro, impresión y guardar.</li>
 * </ol>
 */
public final class ExcelPlantilla implements AutoCloseable {

    /** Fila (desde 0) de los títulos de la tabla: 3 filas de encabezado + 1 vacía. */
    public static final int FILA_TITULOS = 4;

    /** Colores para celdas que muestran un estado (por ejemplo Sana, Revisar, En riesgo). */
    public enum Tono { VERDE, AMBAR, ROJO, GRIS, MIEL }

    // Colores de la marca (los mismos de static/css/style.css)
    static final String CAFE = "6B4A1F";          // --brown: títulos
    static final String TINTA = "2B2118";         // --ink: texto oscuro
    static final String MIEL = "E9A21B";          // --honey: fondo de los títulos de la tabla
    static final String ARENA = "EADFC6";         // --sand: bordes finos
    static final String CREMA_CLARO = "FBF6EA";   // filas alternadas
    static final String GRIS = "7A6A57";          // --muted: texto secundario

    /** Calibri: viene con Excel. Space Grotesk no está instalada en la mayoría de equipos. */
    private static final String LETRA = "Calibri";

    private final XSSFWorkbook libro;
    private final XSSFSheet hoja;
    private final Estilos estilos;
    private final String[] titulos;
    private final int[] anchos;
    private final int ultimaCol;

    private int siguienteFila = FILA_TITULOS + 1;
    private int ultimaFilaDatos = FILA_TITULOS;
    private boolean hayDatos;
    private Row filaTotales;

    /**
     * Crea el libro y la hoja.
     *
     * @param nombreHoja nombre de la pestaña (por ejemplo "Cosechas")
     * @param titulos    títulos de las columnas de la tabla
     * @param anchos     ancho mínimo de cada columna, en caracteres
     */
    public ExcelPlantilla(String nombreHoja, String[] titulos, int[] anchos) {
        this.libro = new XSSFWorkbook();
        this.hoja = libro.createSheet(nombreHoja);
        this.estilos = new Estilos(libro);
        this.titulos = titulos;
        this.anchos = anchos.clone();
        this.ultimaCol = titulos.length - 1;
    }

    // ------------------------------------------------------------------
    // 1. Encabezado: logo, título, "Generado el ..." y filtros aplicados
    // ------------------------------------------------------------------

    /**
     * Escribe el encabezado del reporte y la fila de títulos de la tabla.
     *
     * @param titulo   título grande (por ejemplo "ColmenaPro · Reporte de cosechas")
     * @param generado texto "Generado el ... por ..."
     * @param filtros  texto "Filtros aplicados: ..." o null si el reporte no usa filtros
     * @throws IOException si no se puede leer el logo
     */
    public void encabezado(String titulo, String generado, String filtros) throws IOException {
        // Alto de las 3 filas que ocupa el logo: 36 + 21 + 18 puntos = 48 + 28 + 24 píxeles
        Row fila1 = hoja.createRow(0);
        fila1.setHeightInPoints(36);
        Row fila2 = hoja.createRow(1);
        fila2.setHeightInPoints(21);
        Row fila3 = hoja.createRow(2);
        fila3.setHeightInPoints(18);

        // El texto empieza en la columna B porque el logo ocupa la A.
        // addMergedRegion une varias celdas en una sola (de B hasta la última columna).
        textoUnido(fila1, titulo, estilos.titulo);
        textoUnido(fila2, generado, estilos.subtitulo);
        if (filtros != null) {
            textoUnido(fila3, filtros, estilos.filtros);
        }
        logo();

        Row filaTitulos = hoja.createRow(FILA_TITULOS);
        filaTitulos.setHeightInPoints(32);
        for (int i = 0; i <= ultimaCol; i++) {
            Cell celda = filaTitulos.createCell(i);
            celda.setCellValue(titulos[i]);
            celda.setCellStyle(estilos.encabezado);
        }
    }

    private void textoUnido(Row fila, String texto, XSSFCellStyle estilo) {
        Cell celda = fila.createCell(1);
        celda.setCellValue(texto);
        celda.setCellStyle(estilo);
        hoja.addMergedRegion(new CellRangeAddress(fila.getRowNum(), fila.getRowNum(), 1, ultimaCol));
    }

    /**
     * addPicture guarda la imagen dentro del libro y devuelve su número. Luego
     * se dibuja en la hoja con un Drawing (la "capa" de imágenes de la hoja) y un
     * ClientAnchor (el ancla: dónde empieza y dónde termina la imagen).
     */
    private void logo() throws IOException {
        ClassPathResource recurso = new ClassPathResource("static/img/logo.png");
        if (!recurso.exists()) {
            return; // sin logo el reporte igual sirve
        }
        byte[] bytes;
        try (InputStream entrada = recurso.getInputStream()) {
            bytes = achicar(IOUtils.toByteArray(entrada), 152);
        }
        int indiceImagen = libro.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);

        // CreationHelper crea objetos sin depender del formato (.xls o .xlsx): aquí, el ancla.
        CreationHelper ayudante = libro.getCreationHelper();
        XSSFDrawing dibujo = hoja.createDrawingPatriarch();
        ClientAnchor ancla = ayudante.createClientAnchor();

        // Esquina superior izquierda: celda A1, corrida 8 px a la derecha y 6 px abajo.
        // Los desplazamientos (dx, dy) van en EMU, la unidad de Office; Units convierte desde píxeles.
        ancla.setCol1(0);
        ancla.setRow1(0);
        ancla.setDx1(8 * Units.EMU_PER_PIXEL);
        ancla.setDy1(6 * Units.EMU_PER_PIXEL);

        // Esquina inferior derecha: el logo queda de 76 x 76 px (el original mide 512 px).
        // Termina en la columna A, píxel 84, y en la fila 3, píxel 6 (48 + 28 + 6 = 82 = 6 + 76).
        ancla.setCol2(0);
        ancla.setRow2(2);
        ancla.setDx2(84 * Units.EMU_PER_PIXEL);
        ancla.setDy2(6 * Units.EMU_PER_PIXEL);
        ancla.setAnchorType(ClientAnchor.AnchorType.MOVE_DONT_RESIZE);

        dibujo.createPicture(ancla, indiceImagen);
    }

    /**
     * El logo original mide 512 px y pesa unos 250 KB. Se reduce a 152 px (el doble de
     * lo que se ve en la hoja, para que se vea nítido) y el archivo queda mucho más liviano.
     */
    private static byte[] achicar(byte[] png, int lado) throws IOException {
        BufferedImage original = ImageIO.read(new ByteArrayInputStream(png));
        if (original == null) {
            return png;
        }
        BufferedImage chica = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = chica.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(original, 0, 0, lado, lado, null);
        g.dispose();
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        ImageIO.write(chica, "png", salida);
        return salida.toByteArray();
    }

    // ------------------------------------------------------------------
    // 2. Filas de datos
    // ------------------------------------------------------------------

    /**
     * Agrega una fila de datos. Las filas se alternan entre blanco y crema muy claro.
     *
     * @return la fila, para escribir sus celdas
     */
    public Fila fila() {
        boolean alterna = (siguienteFila - FILA_TITULOS) % 2 == 0;   // una fila sí y otra no
        Row fila = hoja.createRow(siguienteFila);
        ultimaFilaDatos = siguienteFila++;
        hayDatos = true;
        return new Fila(fila, alterna);
    }

    /**
     * Si no hay datos, escribe una sola fila con un mensaje, unida de la primera a la última columna.
     *
     * @param mensaje por ejemplo "No hay cosechas que cumplan el filtro"
     */
    public void sinDatos(String mensaje) {
        Row fila = hoja.createRow(siguienteFila);
        fila.setHeightInPoints(24);
        for (int i = 0; i <= ultimaCol; i++) {
            fila.createCell(i).setCellStyle(estilos.vacio);
        }
        fila.getCell(0).setCellValue(mensaje);
        hoja.addMergedRegion(new CellRangeAddress(siguienteFila, siguienteFila, 0, ultimaCol));
        ultimaFilaDatos = siguienteFila++;
    }


    /** Una fila de datos de la tabla. Cada método escribe una celda con su formato. */
    public final class Fila {
        private final Row fila;
        private final int i;

        private Fila(Row fila, boolean alterna) {
            this.fila = fila;
            this.i = alterna ? 1 : 0;
        }

        /**
         * Texto corto.
         *
         * @param col   columna (desde 0)
         * @param valor valor de la celda (puede ser null)
         * @return la misma fila, para seguir escribiendo celdas
         */
        public Fila texto(int col, String valor) {
            Cell celda = fila.createCell(col);
            celda.setCellValue(valor == null ? "" : valor);
            celda.setCellStyle(estilos.texto[i]);
            medir(col, valor);
            return this;
        }

        /**
         * Texto largo (notas, observaciones): ajusta el texto dentro de la celda.
         *
         * @param col   columna (desde 0)
         * @param valor valor de la celda (puede ser null)
         * @return la misma fila, para seguir escribiendo celdas
         */
        public Fila textoLargo(int col, String valor) {
            Cell celda = fila.createCell(col);
            celda.setCellValue(valor == null ? "" : valor);
            celda.setCellStyle(estilos.textoLargo[i]);
            return this;
        }

        /**
         * Fecha real de Excel (un número con formato dd/mm/yyyy), no texto: así se puede ordenar y filtrar.
         *
         * @param col   columna (desde 0)
         * @param valor fecha (puede ser null)
         * @return la misma fila, para seguir escribiendo celdas
         */
        public Fila fecha(int col, LocalDate valor) {
            Cell celda = fila.createCell(col);
            if (valor != null) {
                celda.setCellValue(valor);
            }
            celda.setCellStyle(estilos.fecha[i]);
            return this;
        }

        /**
         * Número entero con separador de miles ("#,##0").
         *
         * @param col   columna (desde 0)
         * @param valor número (puede ser null)
         * @return la misma fila, para seguir escribiendo celdas
         */
        public Fila entero(int col, Number valor) {
            return numero(col, valor, estilos.entero[i]);
        }

        /**
         * Número con 1 decimal ("#,##0.0"), por ejemplo kilos.
         *
         * @param col   columna (desde 0)
         * @param valor número (puede ser null)
         * @return la misma fila, para seguir escribiendo celdas
         */
        public Fila decimal(int col, Number valor) {
            return numero(col, valor, estilos.decimal[i]);
        }

        /**
         * Etiqueta de estado con color de fondo según el tono (verde, ámbar, rojo...).
         *
         * @param col   columna (desde 0)
         * @param valor texto de la etiqueta, por ejemplo "Sana"
         * @param tono  color de la etiqueta
         * @return la misma fila, para seguir escribiendo celdas
         */
        public Fila etiqueta(int col, String valor, Tono tono) {
            Cell celda = fila.createCell(col);
            celda.setCellValue(valor == null ? "" : valor);
            celda.setCellStyle(estilos.etiqueta.get(tono));
            medir(col, valor);
            return this;
        }

        private Fila numero(int col, Number valor, XSSFCellStyle estilo) {
            Cell celda = fila.createCell(col);
            if (valor != null) {
                celda.setCellValue(valor.doubleValue());
            }
            celda.setCellStyle(estilo);
            return this;
        }
    }

    /** Si un texto es más largo que el ancho fijo, la columna se agranda (hasta 50 caracteres). */
    private void medir(int col, String valor) {
        if (valor != null) {
            anchos[col] = Math.min(50, Math.max(anchos[col], valor.length() + 3));
        }
    }

    // ------------------------------------------------------------------
    // 3. Totales con fórmulas de Excel
    // ------------------------------------------------------------------

    /**
     * Agrega una celda a la fila de totales con una fórmula sobre la columna, por
     * ejemplo {@code total(5, "SUM", "#,##0.0")} escribe =SUM(F6:F20). La primera
     * vez crea la fila de totales (en negrilla, con borde superior doble y la
     * palabra "Total" en la columna A). Si no hay datos no hace nada.
     *
     * @param col     columna (desde 0)
     * @param funcion función de Excel: SUM, COUNT, AVERAGE...
     * @param formato formato del número, por ejemplo "#,##0.0" o {@code 0 "revisiones"}
     */
    public void total(int col, String funcion, String formato) {
        if (!hayDatos) {
            return;
        }
        if (filaTotales == null) {
            // Fila delgada vacía antes de los totales: si los totales quedan pegados a los datos,
            // Excel los mete en el autofiltro y al ordenar la fila "Total" se mezcla con los datos.
            hoja.createRow(siguienteFila++).setHeightInPoints(6);
            filaTotales = hoja.createRow(siguienteFila++);
            filaTotales.setHeightInPoints(20);
            for (int c = 0; c <= ultimaCol; c++) {
                filaTotales.createCell(c).setCellStyle(estilos.total(null));
            }
            filaTotales.getCell(0).setCellValue("Total");
        }
        // En las fórmulas las filas empiezan en 1, por eso el +1. CellReference da la letra de la columna.
        String letra = CellReference.convertNumToColString(col);
        Cell celda = filaTotales.getCell(col);
        celda.setCellFormula(funcion + "(" + letra + (FILA_TITULOS + 2) + ":" + letra + (ultimaFilaDatos + 1) + ")");
        celda.setCellStyle(estilos.total(formato));
    }

    // ------------------------------------------------------------------
    // 4. Usabilidad, impresión y guardar
    // ------------------------------------------------------------------

    /**
     * Termina la hoja (anchos, inmovilizar, autofiltro, impresión), calcula las
     * fórmulas y escribe el archivo.
     *
     * @param salida dónde escribir el .xlsx (por ejemplo, la respuesta HTTP)
     * @throws IOException si no se puede escribir
     */
    public void escribir(OutputStream salida) throws IOException {
        // Anchos fijos para que nada quede cortado. POI mide el ancho en 1/256 de carácter.
        for (int c = 0; c <= ultimaCol; c++) {
            hoja.setColumnWidth(c, anchos[c] * 256);
        }

        // createFreezePane(columnas, filas): inmoviliza todo lo que está ARRIBA de la
        // fila indicada. Así el encabezado y los títulos de la tabla quedan fijos al bajar.
        hoja.createFreezePane(0, FILA_TITULOS + 1);

        // setAutoFilter pone las flechas de filtro en la fila de títulos, solo sobre los datos.
        hoja.setAutoFilter(new CellRangeAddress(FILA_TITULOS, Math.max(ultimaFilaDatos, FILA_TITULOS + 1), 0, ultimaCol));

        impresion();

        // Calcula las fórmulas (SUM, COUNT) y guarda el resultado en el archivo, para que
        // la vista previa del correo o del celular muestre los totales sin abrir Excel.
        libro.getCreationHelper().createFormulaEvaluator().evaluateAll();
        libro.write(salida);
    }

    /** Hoja horizontal, 1 página de ancho, márgenes estrechos y pie "ColmenaPro ... Página X de Y". */
    private void impresion() {
        PrintSetup impresion = hoja.getPrintSetup();
        impresion.setLandscape(true);
        impresion.setPaperSize(PrintSetup.LETTER_PAPERSIZE);   // tamaño carta, el usual en Colombia
        hoja.setFitToPage(true);
        impresion.setFitWidth((short) 1);   // 1 página de ancho
        impresion.setFitHeight((short) 0);  // 0 = las páginas de alto que hagan falta

        // Márgenes "estrechos" de Excel, en pulgadas
        hoja.setMargin(PageMargin.LEFT, 0.25);
        hoja.setMargin(PageMargin.RIGHT, 0.25);
        hoja.setMargin(PageMargin.TOP, 0.75);
        hoja.setMargin(PageMargin.BOTTOM, 0.75);
        hoja.setMargin(PageMargin.HEADER, 0.3);
        hoja.setMargin(PageMargin.FOOTER, 0.3);

        // Repite la fila de títulos de la tabla en cada página impresa
        hoja.setRepeatingRows(new CellRangeAddress(FILA_TITULOS, FILA_TITULOS, -1, -1));

        // &P y &N son códigos de Excel: al imprimir se reemplazan por el número de página y el total.
        Footer pie = hoja.getFooter();
        pie.setLeft("ColmenaPro");
        pie.setRight("Página &P de &N");
    }

    /**
     * Libera la memoria del libro.
     *
     * @throws IOException si no se puede cerrar el libro
     */
    @Override
    public void close() throws IOException {
        libro.close();
    }

    // ------------------------------------------------------------------
    // Estilos
    // ------------------------------------------------------------------

    /**
     * Todos los estilos del libro, creados una sola vez. Un CellStyle guarda el
     * aspecto de una celda (fondo, bordes, alineación, letra y formato de número)
     * y se comparte entre muchas celdas: Excel admite un número limitado de
     * estilos, por eso no se crea uno por celda.
     */
    private static final class Estilos {
        private final XSSFWorkbook libro;
        private final DataFormat formatos;

        final XSSFCellStyle titulo;
        final XSSFCellStyle subtitulo;
        final XSSFCellStyle filtros;
        final XSSFCellStyle encabezado;
        final XSSFCellStyle vacio;

        // [0] = fila normal, [1] = fila alterna
        final XSSFCellStyle[] texto = new XSSFCellStyle[2];
        final XSSFCellStyle[] textoLargo = new XSSFCellStyle[2];
        final XSSFCellStyle[] fecha = new XSSFCellStyle[2];
        final XSSFCellStyle[] entero = new XSSFCellStyle[2];
        final XSSFCellStyle[] decimal = new XSSFCellStyle[2];

        final Map<Tono, XSSFCellStyle> etiqueta = new HashMap<>();
        private final Map<String, XSSFCellStyle> totales = new HashMap<>();
        private final XSSFFont negrillaCafe;

        Estilos(XSSFWorkbook libro) {
            this.libro = libro;
            // DataFormat traduce un formato como "#,##0.0" al número de formato que usa Excel.
            this.formatos = libro.createDataFormat();

            titulo = libro.createCellStyle();
            titulo.setFont(letra(20, true, false, CAFE));
            titulo.setVerticalAlignment(VerticalAlignment.CENTER);

            subtitulo = libro.createCellStyle();
            subtitulo.setFont(letra(11, false, false, GRIS));
            subtitulo.setVerticalAlignment(VerticalAlignment.CENTER);

            filtros = libro.createCellStyle();
            filtros.setFont(letra(10, false, true, CAFE));
            filtros.setVerticalAlignment(VerticalAlignment.CENTER);

            // Títulos de la tabla: fondo miel, café oscuro en negrilla, centrado y con ajuste de texto
            encabezado = celda(MIEL, letra(11, true, false, TINTA));
            encabezado.setAlignment(HorizontalAlignment.CENTER);
            encabezado.setWrapText(true);
            bordes(encabezado, CAFE);

            vacio = celda(null, letra(11, false, true, GRIS));
            vacio.setAlignment(HorizontalAlignment.CENTER);

            XSSFFont normal = letra(11, false, false, TINTA);
            for (int i = 0; i < 2; i++) {
                String fondo = i == 1 ? CREMA_CLARO : null;
                texto[i] = celda(fondo, normal);
                textoLargo[i] = celda(fondo, normal);
                textoLargo[i].setWrapText(true);
                textoLargo[i].setVerticalAlignment(VerticalAlignment.TOP);
                fecha[i] = celda(fondo, normal);
                fecha[i].setDataFormat(formatos.getFormat("dd/mm/yyyy"));
                fecha[i].setAlignment(HorizontalAlignment.CENTER);
                entero[i] = celda(fondo, normal);
                entero[i].setDataFormat(formatos.getFormat("#,##0"));
                decimal[i] = celda(fondo, normal);
                decimal[i].setDataFormat(formatos.getFormat("#,##0.0"));
            }

            // Etiquetas de estado: fondo claro y letra oscura del mismo color (contraste AA)
            etiqueta.put(Tono.VERDE, etiqueta("DCEFE3", "1E6B40"));
            etiqueta.put(Tono.AMBAR, etiqueta("FBF1D3", "7A5A08"));
            etiqueta.put(Tono.ROJO, etiqueta("F8E1DE", "9A2D21"));
            etiqueta.put(Tono.GRIS, etiqueta("EEEBE6", "5E574F"));
            etiqueta.put(Tono.MIEL, etiqueta("FCEBC7", CAFE));

            negrillaCafe = letra(11, true, false, CAFE);
        }

        /** Estilo de la fila de totales: negrilla café con borde superior doble. Uno por formato. */
        XSSFCellStyle total(String formato) {
            return totales.computeIfAbsent(formato == null ? "" : formato, f -> {
                XSSFCellStyle e = celda(null, negrillaCafe);
                if (!f.isEmpty()) {
                    e.setDataFormat(formatos.getFormat(f));
                }
                e.setBorderTop(BorderStyle.DOUBLE);
                e.setTopBorderColor(color(CAFE));
                return e;
            });
        }

        private XSSFCellStyle etiqueta(String fondo, String letra) {
            XSSFCellStyle e = celda(fondo, letra(11, true, false, letra));
            e.setAlignment(HorizontalAlignment.CENTER);
            return e;
        }

        /** Font es la letra: tipo, tamaño, negrilla, cursiva y color. */
        private XSSFFont letra(int tamano, boolean negrilla, boolean cursiva, String hex) {
            XSSFFont f = libro.createFont();
            f.setFontName(LETRA);
            f.setFontHeightInPoints((short) tamano);
            f.setBold(negrilla);
            f.setItalic(cursiva);
            f.setColor(color(hex));
            return f;
        }

        /** Estilo base de una celda de la tabla: fondo (o ninguno), letra y bordes finos color arena. */
        private XSSFCellStyle celda(String fondo, XSSFFont letra) {
            XSSFCellStyle e = libro.createCellStyle();
            e.setFont(letra);
            e.setVerticalAlignment(VerticalAlignment.CENTER);
            if (fondo != null) {
                e.setFillForegroundColor(color(fondo));
                e.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            }
            bordes(e, ARENA);
            return e;
        }

        private static void bordes(XSSFCellStyle e, String hex) {
            XSSFColor c = color(hex);
            e.setBorderTop(BorderStyle.THIN);
            e.setBorderBottom(BorderStyle.THIN);
            e.setBorderLeft(BorderStyle.THIN);
            e.setBorderRight(BorderStyle.THIN);
            e.setTopBorderColor(c);
            e.setBottomBorderColor(c);
            e.setLeftBorderColor(c);
            e.setRightBorderColor(c);
        }

        /** Convierte "6B4A1F" en un color RGB de Excel. */
        private static XSSFColor color(String hex) {
            int rgb = Integer.parseInt(hex, 16);
            return new XSSFColor(new byte[] { (byte) (rgb >> 16), (byte) (rgb >> 8), (byte) rgb }, null);
        }
    }
}
