package commands;

import core.Command;
import core.CommandRegistry;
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
        
        if (ctx.workspace().isInside(nuevaCarpeta) == false) {
            ctx.io().println("Acceso denegado: Intento de operar fuera de la carpeta simulada.");
        } else if (nuevaCarpeta.exists() == true) {
            ctx.io().println("Ya existe un subdirectorio o archivo con el nombre " + nombreCarpeta + ".");
        } else if (nuevaCarpeta.mkdir() == false) {
            ctx.io().println("No se pudo crear la carpeta " + nombreCarpeta + ".");
        }
    }

    public void mfile(String nombreArchivo) {
        File nuevoArchivo = new File(ctx.current(), nombreArchivo);
        
        if (ctx.workspace().isInside(nuevoArchivo) == false) {
            ctx.io().println("Acceso denegado: Intento de operar fuera de la carpeta simulada.");
        } else if (nuevoArchivo.exists() == true) {
            ctx.io().println("Error: Ya existe un archivo con ese nombre.");
        } else {
            try {
                if (nuevoArchivo.createNewFile() == false) {
                    ctx.io().println("No se pudo crear el archivo " + nombreArchivo + ".");
                }
            } catch (IOException e) {
                ctx.io().println("Error al crear el archivo: " + e.getMessage());
            }
        }
    }

    public void rm(String nombreDestino) {
        File destino = new File(ctx.current(), nombreDestino);
        
        if (ctx.workspace().isInside(destino) == false) {
            ctx.io().println("Acceso denegado: Intento de operar fuera de la carpeta simulada.");
            return;
        }
        
        if (destino.exists() == true) {
            if (borrarRecursivo(destino) == false) {
                ctx.io().println("No se pudo eliminar por completo " + nombreDestino + ".");
            }
        } else {
            ctx.io().println("El sistema no puede encontrar el archivo especificado.");
        }
    }

    private boolean borrarRecursivo(File archivoActual) {
        boolean todoBorrado = true;
        
        if (archivoActual.isDirectory() == true) {
            File[] arreglitoHijos = archivoActual.listFiles();
            
            if (arreglitoHijos != null) {
                for (int i = 0; i < arreglitoHijos.length; i++) {
                    if (borrarRecursivo(arreglitoHijos[i]) == false) {
                        todoBorrado = false;
                    }
                }
            }
        }
        return archivoActual.delete() && todoBorrado;
    }

    public void cd(String destinoCarpeta) {
        File destino = null;
        
        if (destinoCarpeta.equals("..")) {
            File padre = ctx.current().getParentFile();
            
            if (padre == null || ctx.workspace().isInside(padre) == false) {
                return;
            }
            destino = padre;
        } else {
            destino = new File(ctx.current(), destinoCarpeta);
        }

        if (ctx.workspace().isInside(destino) == false) {
            ctx.io().println("Acceso denegado o ruta fuera del limite de la simulacion.");
        } else if (destino.exists() == false) {
            ctx.io().println("El sistema no puede encontrar la ruta especificada.");
        } else if (destino.isDirectory() == false) {
            ctx.io().println("El directorio no es valido.");
        } else {
            ctx.setCurrent(destino);
        }
    }

    public void dir() {
        File[] listaArchivos = ctx.current().listFiles();
        
        if (listaArchivos == null) {
            ctx.io().println("El sistema no puede encontrar la ruta especificada.");
            return;
        }
        
        ctx.io().println(" Directorio de " + ctx.workspace().display(ctx.current()));
        ctx.io().println("");
        
        if (listaArchivos != null) {
            for (int i = 0; i < listaArchivos.length; i++) {
                File archivoTemp = listaArchivos[i];
                
                if (archivoTemp.isDirectory() == true) {
                    ctx.io().println("               <DIR>          " + archivoTemp.getName());
                } else {
                    ctx.io().println("                              " + archivoTemp.getName());
                }
            }
        }
    }

    public void ren(String nombreViejo, String nombreNuevo) {
        File viejo = new File(ctx.current(), nombreViejo);
        File nuevo = new File(ctx.current(), nombreNuevo);

        if (ctx.workspace().isInside(viejo) == false) {
            ctx.io().println("Acceso denegado: Intento de operar fuera de la carpeta simulada.");
            return;
        }

        if (viejo.exists() == false) {
            ctx.io().println("El sistema no puede encontrar el archivo especificado.");
            return; 
        }

        if (nuevo.exists() == true) {
            ctx.io().println("Un archivo con el mismo nombre ya existe.");
            return;
        }

        if (viejo.renameTo(nuevo) == false) {
            ctx.io().println("No se pudo renombrar " + nombreViejo + ".");
        }
    }

    public void tree() {
        ctx.io().println("Listado de rutas de carpetas");
        ctx.io().println(ctx.workspace().display(ctx.current()));
        imprimirArbol(ctx.current(), "");
    }

    private void imprimirArbol(File carpeta, String espaciado) {
        File[] arregloArchivos = carpeta.listFiles();
        
        if (arregloArchivos != null) {
            for (int i = 0; i < arregloArchivos.length; i++) {
                File temp = arregloArchivos[i];
                ctx.io().println(espaciado + "+---" + temp.getName());
                
                if (temp.isDirectory() == true) {
                    imprimirArbol(temp, espaciado + "|   ");
                }
            }
        }
    }

    /** Conecta los metodos de arriba con el registro de comandos. */
    public static void register(CommandRegistry registry) {
        registry.register(new Nav("Mkdir", "Crea una nueva carpeta.", 1, (nav, args) -> nav.mkdir(args[0])));
        registry.register(new Nav("Mfile", "Crea un nuevo archivo.", 1, (nav, args) -> nav.mfile(args[0])));
        registry.register(new Nav("Rm", "Elimina un archivo o carpeta y su contenido.", 1, (nav, args) -> nav.rm(args[0])));
        registry.register(new Nav("Cd", "Cambia a la carpeta indicada.", 1, (nav, args) -> nav.cd(args[0])));
        registry.register(new Nav("..", "Regresa a la carpeta anterior.", 0, (nav, args) -> nav.cd("..")));
        registry.register(new Nav("Dir", "Lista archivos y carpetas de la carpeta actual.", 0, (nav, args) -> nav.dir()));
        registry.register(new Nav("Ren", "Renombra un archivo o carpeta.", 2, (nav, args) -> nav.ren(args[0], args[1])));
        registry.register(new Nav("Tree", "Muestra la estructura en forma de arbol.", 0, (nav, args) -> nav.tree()));
    }

    private interface Accion {
        void ejecutar(NavCommands nav, String[] args);
    }

    private static class Nav implements Command {
        private final String nombre;
        private final String descripcion;
        private final int minimoArgs;
        private final Accion accion;

        Nav(String nombre, String descripcion, int minimoArgs, Accion accion) {
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.minimoArgs = minimoArgs;
            this.accion = accion;
        }

        public String name() { return nombre; }
        public String description() { return descripcion; }

        public void execute(String[] args, ConsoleContext ctx) {
            if (args.length < minimoArgs) {
                ctx.io().println("La sintaxis del comando no es correcta.");
                return;
            }
            accion.ejecutar(new NavCommands(ctx), args);
        }
    }
}
