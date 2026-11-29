package vista;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

/** Carga y guarda en memoria las imágenes de las cartas: carpeta/NombreDeLaCarta.png */
public class ImagenesCartas {

	private final String carpeta;
	private final Map<String, BufferedImage> cache = new HashMap<>();

	public ImagenesCartas(String carpeta) {
		this.carpeta = carpeta;
	}

	/** Devuelve la imagen de la carta, o null si el archivo no existe o no se puede leer. */
	public BufferedImage get(String nombreCarta) {
		if (!cache.containsKey(nombreCarta)) {
			BufferedImage imagen = null;
			File archivo = new File(carpeta, nombreCarta + ".png");
			if (archivo.isFile()) {
				try {
					imagen = ImageIO.read(archivo);
				} catch (IOException e) {
					imagen = null;
				}
			}
			cache.put(nombreCarta, imagen);   // también se guarda el null para no releer el disco
		}
		return cache.get(nombreCarta);
	}
}
