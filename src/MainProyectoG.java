import javax.swing.JFrame;
import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.GLCanvas;
//--------------3
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.glu.GLUquadric;
//------------------------------------------------------------------------------------------------1
import com.jogamp.opengl.util.FPSAnimator;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
//----------4
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import com.jogamp.opengl.util.texture.Texture;
import com.jogamp.opengl.util.texture.TextureIO;




public class MainProyectoG implements GLEventListener {
    private final GLU glu = new GLU();    
    // distancia al objeto
    
   

    private float camAngle = 0;
    
    private Texture treeTexture;
    private Texture groundTexture;
    
    private float camYaw = 0.0f;    // giro izquierda/derecha
    private float camPitch = 20.0f; // inclinación arriba/abajo
    private float camDistance = 6.0f; // distancia desde el árbol


   

//--------------------------------------------------------------------------------2
@Override

public void init(GLAutoDrawable drawable) {
    GL2 gl = drawable.getGL().getGL2();
    gl.glEnable(GL.GL_DEPTH_TEST);

    // ILUMINACIÓN Y NORMALIZACIÓN 
    gl.glEnable(GL2.GL_LIGHTING);
    gl.glEnable(GL2.GL_LIGHT0);
    gl.glEnable(GL2.GL_COLOR_MATERIAL);
    gl.glColorMaterial(GL2.GL_FRONT, GL2.GL_AMBIENT_AND_DIFFUSE);
    gl.glShadeModel(GL2.GL_SMOOTH);
    gl.glEnable(GL2.GL_NORMALIZE);

    // Fondo
    gl.glClearColor(0.5f, 0.7f, 1.0f, 1.0f);

    // Luz: AMBIENTE + DIFUSA + ESPECULAR 
    float[] globalAmbient = {0.12f, 0.12f, 0.12f, 1f};
    float[] diffuse = {0.95f, 0.9f, 0.8f, 1f}; // cálida 
    float[] specular = {1f, 1f, 1f, 1f};
    float[] position = {5f, 6f, 4f, 1f};

    gl.glLightModelfv(GL2.GL_LIGHT_MODEL_AMBIENT, globalAmbient, 0);
    gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_DIFFUSE, diffuse, 0);
    gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_SPECULAR, specular, 0);
    gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, position, 0);
    
    

    // Textura
    try {
        treeTexture = TextureIO.newTexture(
            getClass().getResourceAsStream("/tree.png"),
            false,
            "png"
        );
        System.out.println("Textura cargada OK");
    } catch (Exception ex) {
        System.out.println("Error cargando textura: " + ex.getMessage());
    }
    try {
        groundTexture = TextureIO.newTexture(
            getClass().getResourceAsStream("ground.png"), 
            false,
            "png"
        );
        System.out.println("Suelo cargado OK");
    } catch (Exception ex) {
        System.out.println("Error cargando suelo: " + ex.getMessage());
    }

    gl.glEnable(GL.GL_BLEND);
    gl.glBlendFunc(GL.GL_SRC_ALPHA, GL.GL_ONE_MINUS_SRC_ALPHA);
}




    @Override
    public void dispose(GLAutoDrawable drawable) {
        System.out.println("OpenGL cerrado ❌");
    }
//----------------------------------------------------------------------------------2
    
    @Override
    public void display(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();

        gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
        gl.glLoadIdentity();

        // -------------------- CÁMARA ORBITAL --------------------
        float radYaw = (float)Math.toRadians(camYaw);
        float radPitch = (float)Math.toRadians(camPitch);

        // Coordenadas orbitales
        float camX = (float)(Math.cos(radYaw) * Math.cos(radPitch) * camDistance);
        float camZ = (float)(Math.sin(radYaw) * Math.cos(radPitch) * camDistance);
        float camY = (float)(Math.sin(radPitch) * camDistance);

        // Cámara mirando al centro (0,0,0)
        glu.gluLookAt(
            camX, camY, camZ,
            0f, 1.5f, 0f,   // centro del árbol 
            0f, 1f, 0f
        );

        //gl.glRotatef(angulo, 0, 1, 0);
        //angulo += 0.5f;
        
        drawGround(gl);
        
        gl.glDisable(GL2.GL_TEXTURE_2D);        // asegura que textura está apagada
        if (treeTexture != null) treeTexture.disable(gl);
        
        gl.glDisable(GL2.GL_COLOR_MATERIAL);    // usa materiales explícitos en drawTrunk
        drawTrunk(gl);
        gl.glEnable(GL2.GL_COLOR_MATERIAL);

        // Hojas: 
        if (treeTexture != null) {
            gl.glEnable(GL2.GL_TEXTURE_2D);
            // Asegura la textura se MODULA con el color/material 
            gl.glTexEnvi(GL2.GL_TEXTURE_ENV, GL2.GL_TEXTURE_ENV_MODE, GL2.GL_MODULATE);

            // Forza material 
            float[] matAmb = {1f, 1f, 1f, 1f};
            float[] matDiff = {1f, 1f, 1f, 1f};
            float[] matSpec = {0.2f, 0.2f, 0.2f, 1f};
            gl.glMaterialfv(GL.GL_FRONT_AND_BACK, GL2.GL_AMBIENT, matAmb, 0);
            gl.glMaterialfv(GL.GL_FRONT_AND_BACK, GL2.GL_DIFFUSE, matDiff, 0);
            gl.glMaterialfv(GL.GL_FRONT_AND_BACK, GL2.GL_SPECULAR, matSpec, 0);
            gl.glMaterialf(GL.GL_FRONT_AND_BACK, GL2.GL_SHININESS, 8f);

            treeTexture.enable(gl);
            treeTexture.bind(gl);
        } else {
            gl.glDisable(GL2.GL_TEXTURE_2D);
        }

        // -- PIRÁMIDE 1 (base de hojas)
        gl.glPushMatrix();
            gl.glTranslatef(0f, 2f, 0f);
            gl.glScalef(1.2f, 1.2f, 1.2f);
           
            gl.glColor3f(1f, 1f, 1f);
            drawPyramid(gl);
        gl.glPopMatrix();

        // -- PIRÁMIDE 2 (media)
        gl.glPushMatrix();
            gl.glTranslatef(0f, 3f, 0f);
            gl.glScalef(0.8f, 0.8f, 0.8f);
            gl.glColor3f(1f, 1f, 1f);
            drawPyramid(gl);
        gl.glPopMatrix();

        // -- PIRÁMIDE 3 (punta)
        gl.glPushMatrix();
            gl.glTranslatef(0f, 3.5f, 0f);
            gl.glScalef(0.5f, 0.5f, 0.5f);
            gl.glColor3f(1f, 1f, 1f);
            drawPyramid(gl);
        gl.glPopMatrix();

        // Desactiva textura al final
        if (treeTexture != null) {
            treeTexture.disable(gl);
        }
        gl.glDisable(GL2.GL_TEXTURE_2D);

        }




    @Override
    public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
        GL2 gl = drawable.getGL().getGL2();

        if (height == 0) height = 1; // evitar division entre 0
        float aspect = (float) width / height;

        gl.glMatrixMode(GL2.GL_PROJECTION);

        // Proyección en perspectiva
        glu.gluPerspective(45.0, aspect, 1.0, 100.0);

        gl.glMatrixMode(GL2.GL_MODELVIEW);
        gl.glLoadIdentity();
    }
    private void drawGround(GL2 gl) {
        gl.glPushMatrix();

        gl.glDisable(GL2.GL_LIGHTING);  

        groundTexture.enable(gl);
        groundTexture.bind(gl);

        gl.glBegin(GL2.GL_QUADS);

        float size = 2f;       // tamaño del suelo
        float repeat = 1f;     // cuántas veces se repite la textura

        gl.glTexCoord2f(0, 0); 
        gl.glVertex3f(-size, -0f, -size);

        gl.glTexCoord2f(repeat, 0);
        gl.glVertex3f(size, -0f, -size);

        gl.glTexCoord2f(repeat, repeat);
        gl.glVertex3f(size, -0f, size);

        gl.glTexCoord2f(0, repeat);
        gl.glVertex3f(-size, -0f, size);

        gl.glEnd();

        groundTexture.disable(gl);

        gl.glEnable(GL2.GL_LIGHTING); // restaurar iluminación
        gl.glPopMatrix();
    }

    private void drawPyramid(GL2 gl) {
        // vértices
        float[] apex = {0f, 1f, 0f};
        float[] v0 = {-1f, -1f, 1f};
        float[] v1 = {1f, -1f, 1f};
        float[] v2 = {1f, -1f, -1f};
        float[] v3 = {-1f, -1f, -1f};

        gl.glBegin(GL2.GL_TRIANGLES);

        // frontal (apex, v0, v1)
        setNormal(gl, apex, v0, v1);
        gl.glTexCoord2f(0.5f, 1f); gl.glVertex3f(apex[0], apex[1], apex[2]);
        gl.glTexCoord2f(0f, 0f);   gl.glVertex3f(v0[0], v0[1], v0[2]);
        gl.glTexCoord2f(1f, 0f);   gl.glVertex3f(v1[0], v1[1], v1[2]);

        // derecha (apex, v1, v2)
        setNormal(gl, apex, v1, v2);
        gl.glTexCoord2f(0.5f, 1f); gl.glVertex3f(apex[0], apex[1], apex[2]);
        gl.glTexCoord2f(0f, 0f);   gl.glVertex3f(v1[0], v1[1], v1[2]);
        gl.glTexCoord2f(1f, 0f);   gl.glVertex3f(v2[0], v2[1], v2[2]);

        // atrás (apex, v2, v3)
        setNormal(gl, apex, v2, v3);
        gl.glTexCoord2f(0.5f, 1f); gl.glVertex3f(apex[0], apex[1], apex[2]);
        gl.glTexCoord2f(0f, 0f);   gl.glVertex3f(v2[0], v2[1], v2[2]);
        gl.glTexCoord2f(1f, 0f);   gl.glVertex3f(v3[0], v3[1], v3[2]);

        // izquierda (apex, v3, v0)
        setNormal(gl, apex, v3, v0);
        gl.glTexCoord2f(0.5f, 1f); gl.glVertex3f(apex[0], apex[1], apex[2]);
        gl.glTexCoord2f(0f, 0f);   gl.glVertex3f(v3[0], v3[1], v3[2]);
        gl.glTexCoord2f(1f, 0f);   gl.glVertex3f(v0[0], v0[1], v0[2]);

        gl.glEnd();

        // base
        gl.glBegin(GL2.GL_QUADS);
        gl.glNormal3f(0f, -1f, 0f);
        gl.glTexCoord2f(0f,0f); gl.glVertex3f(v0[0], v0[1], v0[2]);
        gl.glTexCoord2f(1f,0f); gl.glVertex3f(v1[0], v1[1], v1[2]);
        gl.glTexCoord2f(1f,1f); gl.glVertex3f(v2[0], v2[1], v2[2]);
        gl.glTexCoord2f(0f,1f); gl.glVertex3f(v3[0], v3[1], v3[2]);
        gl.glEnd();
    }


    private void setNormal(GL2 gl, float[] v0, float[] v1, float[] v2) {
        float ux = v1[0] - v0[0];
        float uy = v1[1] - v0[1];
        float uz = v1[2] - v0[2];
        float vx = v2[0] - v0[0];
        float vy = v2[1] - v0[1];
        float vz = v2[2] - v0[2];
        float nx = uy * vz - uz * vy;
        float ny = uz * vx - ux * vz;
        float nz = ux * vy - uy * vx;
        float len = (float) Math.sqrt(nx*nx + ny*ny + nz*nz);
        if (len == 0) len = 1;
        nx /= len; ny /= len; nz /= len;
        gl.glNormal3f(nx, ny, nz);
    }
    
    //--------------------------------------------------------------Tronco
    private void drawTrunk(GL2 gl) {
        gl.glPushMatrix();

        gl.glDisable(GL2.GL_TEXTURE_2D);
        if (treeTexture != null) treeTexture.disable(gl);

        // Material del tronco
        float[] amb = {0.20f, 0.10f, 0.04f, 1.0f};
        float[] diff = {0.45f, 0.25f, 0.08f, 1.0f};
        float[] spec = {0.05f, 0.05f, 0.05f, 1.0f};
        float shin = 8.0f;

        gl.glMaterialfv(GL.GL_FRONT_AND_BACK, GL2.GL_AMBIENT, amb, 0);
        gl.glMaterialfv(GL.GL_FRONT_AND_BACK, GL2.GL_DIFFUSE, diff, 0);
        gl.glMaterialfv(GL.GL_FRONT_AND_BACK, GL2.GL_SPECULAR, spec, 0);
        gl.glMaterialf(GL.GL_FRONT_AND_BACK, GL2.GL_SHININESS, shin);

     
        float baseY = -0.2f;  // antes -1.4, muy abajo
        float altura = 2.0f;

        gl.glTranslatef(0f, baseY, 0f);
        gl.glRotatef(-90f, 1f, 0f, 0f);

        GLUquadric quad = glu.gluNewQuadric();
        glu.gluQuadricNormals(quad, GLU.GLU_SMOOTH);
        glu.gluQuadricTexture(quad, false);

        float radioBase = 0.25f;
        float radioTop = 0.20f;

        glu.gluCylinder(quad, radioBase, radioTop, altura, 32, 8);

        // base del tronco
        glu.gluQuadricOrientation(quad, GLU.GLU_OUTSIDE);
        glu.gluDisk(quad, 0.0, radioBase, 20, 1);

        glu.gluDeleteQuadric(quad);

        gl.glPopMatrix();
    }




    public static void main(String[] args) {
        JFrame frame = new JFrame("ProyectoG - JOGL Test");
        GLProfile profile = GLProfile.get(GLProfile.GL2);
        GLCapabilities capabilities = new GLCapabilities(profile);
        GLCanvas canvas = new GLCanvas(capabilities);

        MainProyectoG renderer = new MainProyectoG();
        canvas.addGLEventListener(renderer);
        canvas.setSize(800, 600);

        frame.getContentPane().add(canvas);

        // KeyListener
        frame.addKeyListener(new KeyListener() {
            @Override public void keyPressed(KeyEvent e) {

                switch (e.getKeyCode()) {

                    case KeyEvent.VK_A -> renderer.camYaw -= 3;
                    case KeyEvent.VK_D -> renderer.camYaw += 3;


                    case KeyEvent.VK_UP -> {
                        renderer.camPitch += 2;
                        if (renderer.camPitch > 89) renderer.camPitch = 89;
                    }

                    case KeyEvent.VK_DOWN -> {
                        renderer.camPitch -= 2;
                        if (renderer.camPitch < -10) renderer.camPitch = -10;
                    }

                    case KeyEvent.VK_W -> renderer.camDistance -= 0.2f;
                    case KeyEvent.VK_S -> renderer.camDistance += 0.2f;
                }

                // límites del acercamiento
                if (renderer.camDistance < 2) renderer.camDistance = 2;
                if (renderer.camDistance > 20) renderer.camDistance = 20;
            }

            @Override public void keyReleased(KeyEvent e) {}
            @Override public void keyTyped(KeyEvent e) {}
        });

        frame.setSize(frame.getContentPane().getPreferredSize());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setVisible(true);
        frame.requestFocusInWindow();

        FPSAnimator animator = new FPSAnimator(canvas, 60);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                animator.stop();
                System.exit(0);
            }
        });
        animator.start();
    }

}
