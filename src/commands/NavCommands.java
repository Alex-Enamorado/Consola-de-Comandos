package commands;

import core.ConsoleContext;
import java.io.File;
import java.io.IOException;

public class NavCommands {

    private ConsoleContext ctx;

    public NavCommands(ConsoleContext ctx) {
        this.ctx = ctx;
    }

    public void mkdir(String nombreCarpeta) {
        File nuevaCarpeta = new File(ctx.current(), nombreCarpeta);
        
        if (nuevaCarpeta.exists() == true) {
            System.out.println("Ya existe un subdirectorio o archivo con el nombre " + nombreCarpeta + ".");
        } else {
            nuevaCarpeta.mkdir();
        }
    }

    public void mfile(String nombreArchivo) {
        File nuevoArchivo = new File(ctx.current(), nombreArchivo);
        
        if (nuevoArchivo.exists() == true) {
            System.out.println("Error: Ya existe un archivo con ese nombre.");
        } else {
            try {
                nuevoArchivo.createNewFile();
            } catch (IOException e) {
                System.out.println("Error al crear el archivo.");
            }
        }
    }

    public void rm(String nombreDestino) {
        File destino = new File(ctx.current(), nombreDestino);
        
        if (ctx.workspace().isInside(destino) == false) {
            System.out.println("Acceso denegado: Intento de operar fuera de la carpeta simulada.");
            return;
        }
        
        if (destino.exists() == true) {
            borrarRecursivo(destino);
        } else {
            System.out.println("El sistema no puede encontrar el archivo especificado.");
        }
    }

    private void borrarRecursivo(File archivoActual) {
        if (archivoActual.isDirectory() == true) {
            File[] arreglitoHijos = archivoActual.listFiles();
            
            if (arreglitoHijos != null) {
                for (int i = 0; i < arreglitoHijos.length; i++) {
                    borrarRecursivo(arreglitoHijos[i]); 
                }
            }
        }
        archivoActual.delete();
    }

    public void cd(String destinoCarpeta) {
        File destino = null;
        
        if (destinoCarpeta.equals("..")) {
            destino = ctx.current().getParentFile();
        } else {
            destino = new File(ctx.current(), destinoCarpeta);
        }

        if (destino != null) {
            if (ctx.workspace().isInside(destino) == true) {
                if (destino.isDirectory() == true) {
                    ctx.setCurrent(destino);
                } else {
                    System.out.println("El nombre del directorio no es valido.");
                }
            } else {
                System.out.println("Acceso denegado o ruta fuera del limite de la simulacion.");
            }
        }
    }

    public void dir() {
        File[] listaArchivos = ctx.current().listFiles();
        System.out.println(" Directorio de " + ctx.current().getAbsolutePath());
        System.out.println();
        
        if (listaArchivos != null) {
            for (int i = 0; i < listaArchivos.length; i++) {
                File archivoTemp = listaArchivos[i];
                
                if (archivoTemp.isDirectory() == true) {
                    System.out.println("               <DIR>          " + archivoTemp.getName());
                } else {
                    System.out.println("                              " + archivoTemp.getName());
                }
            }
        }
    }

    public void ren(String nombreViejo, String nombreNuevo) {
        File viejo = new File(ctx.current(), nombreViejo);
        File nuevo = new File(ctx.current(), nombreNuevo);

        if (ctx.workspace().isInside(viejo) == false) {
            System.out.println("Acceso denegado: Intento de operar fuera de la carpeta simulada.");
            return;
        }

        if (viejo.exists() == false) {
            System.out.println("El sistema no puede encontrar el archivo especificado.");
            return; 
        }

        if (nuevo.exists() == true) {
            System.out.println("Un archivo con el mismo nombre ya existe.");
            return;
        }

        viejo.renameTo(nuevo);
    }

    public void tree() {
        System.out.println("Listado de rutas de carpetas");
        System.out.println(ctx.current().getAbsolutePath());
        imprimirArbol(ctx.current(), "");
    }

    private void imprimirArbol(File carpeta, String espaciado) {
        File[] arregloArchivos = carpeta.listFiles();
        
        if (arregloArchivos != null) {
            for (int i = 0; i < arregloArchivos.length; i++) {
                File temp = arregloArchivos[i];
                System.out.println(espaciado + "+---" + temp.getName());
                
                if (temp.isDirectory() == true) {
                    imprimirArbol(temp, espaciado + "|   ");
                }
            }
        }
    }
}