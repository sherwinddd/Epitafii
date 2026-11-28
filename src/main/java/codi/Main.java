package codi;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    
	
	public static String describir(Carta carta) {
        return carta.getName() + " (vida " + carta.getHealth() + ", ataque " + carta.getDamage() + ", coste " + carta.getCost() + ")";
    }
	
	
}