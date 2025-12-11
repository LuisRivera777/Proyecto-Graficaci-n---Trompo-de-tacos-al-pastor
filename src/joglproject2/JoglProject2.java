package joglproject2;

import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.GLJPanel;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.glu.GLUquadric;
import com.jogamp.opengl.util.FPSAnimator;
import com.jogamp.opengl.util.texture.Texture;
import com.jogamp.opengl.util.texture.TextureIO;

import javax.swing.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;

class TrompoRealista implements GLEventListener, MouseMotionListener, KeyListener {

    private GLU glu;

    private float rotationControlada = 0f;

    private float lightX = 2f, lightY = 0f, lightZ = 3f;
    private int canvasWidth = 800, canvasHeight = 600;

    private float intensidadFuego = 1.0f;
    private float intensidadMin = 0.2f;
    private float intensidadMax = 5.0f;

    private Texture texturaCarne;
    private Texture texturaPina;

    private float carneNivel = 1.0f;
    private float pasoDesgaste = 0.07f;

    public static void main(String[] args) {
        GLProfile profile = GLProfile.get(GLProfile.GL2);
        GLCapabilities caps = new GLCapabilities(profile);
        GLJPanel canvas = new GLJPanel(caps);

        TrompoRealista app = new TrompoRealista();
        canvas.addGLEventListener(app);
        canvas.addMouseMotionListener(app);
        canvas.addKeyListener(app);
        canvas.setFocusable(true);
        canvas.requestFocus();

        JFrame frame = new JFrame("Trompo al Pastor 3D - Fuego Controlado");
        frame.getContentPane().add(canvas);
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        FPSAnimator animator = new FPSAnimator(canvas, 60);
        animator.start();
    }

    @Override
    public void init(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        glu = new GLU();

        gl.glEnable(GL2.GL_DEPTH_TEST);
        gl.glClearColor(0.05f, 0.05f, 0.05f, 1f);

        gl.glEnable(GL2.GL_LIGHTING);
        gl.glEnable(GL2.GL_LIGHT0);
        gl.glEnable(GL2.GL_COLOR_MATERIAL);
        gl.glColorMaterial(GL2.GL_FRONT_AND_BACK, GL2.GL_AMBIENT_AND_DIFFUSE);

        try {
            texturaCarne = TextureIO.newTexture(new File("pastor.jpg"), true);
            texturaPina = TextureIO.newTexture(new File("pina.jpg"), true);

            texturaCarne.setTexParameteri(gl, GL2.GL_TEXTURE_MIN_FILTER,
                    GL2.GL_LINEAR_MIPMAP_LINEAR);
            texturaCarne.setTexParameteri(gl, GL2.GL_TEXTURE_MAG_FILTER,
                    GL2.GL_LINEAR);

            texturaPina.setTexParameteri(gl, GL2.GL_TEXTURE_MIN_FILTER,
                    GL2.GL_LINEAR_MIPMAP_LINEAR);
            texturaPina.setTexParameteri(gl, GL2.GL_TEXTURE_MAG_FILTER,
                    GL2.GL_LINEAR);

        } catch (IOException e) {
            System.err.println("Error cargando texturas.");
        }
    }

    private void drawEscenario(GL2 gl) {

        gl.glPushMatrix();
        gl.glDisable(GL2.GL_TEXTURE_2D);

        gl.glColor3f(0.25f, 0.25f, 0.28f);
        gl.glBegin(GL2.GL_QUADS);
        gl.glVertex3f(-8, -3.1f, -8);
        gl.glVertex3f( 8, -3.1f, -8);
        gl.glVertex3f( 8, -3.1f,  8);
        gl.glVertex3f(-8, -3.1f,  8);
        gl.glEnd();

        gl.glColor3f(0.15f, 0.15f, 0.17f);
        gl.glBegin(GL2.GL_LINES);
        for (float i = -8; i <= 8; i += 0.8f) {
            gl.glVertex3f(i, -3.099f, -8);
            gl.glVertex3f(i, -3.099f,  8);
            gl.glVertex3f(-8, -3.099f, i);
            gl.glVertex3f( 8, -3.099f, i);
        }
        gl.glEnd();
        gl.glPopMatrix();

        gl.glPushMatrix();
        gl.glDisable(GL2.GL_TEXTURE_2D);

        gl.glColor3f(0.11f, 0.11f, 0.13f);
        gl.glBegin(GL2.GL_QUADS);
        gl.glVertex3f(-8, -3.1f, -8);
        gl.glVertex3f( 8, -3.1f, -8);
        gl.glVertex3f( 8,  6f,   -8);
        gl.glVertex3f(-8,  6f,   -8);
        gl.glEnd();

        gl.glColor3f(0.16f, 0.16f, 0.17f);
        gl.glBegin(GL2.GL_LINES);
        for (float i = -8; i <= 8; i += 0.9f) {
            gl.glVertex3f(i, -3.1f, -8);
            gl.glVertex3f(i,  6f,   -8);
        }
        for (float j = -3.1f; j <= 6f; j += 0.9f) {
            gl.glVertex3f(-8, j, -8);
            gl.glVertex3f( 8, j, -8);
        }
        gl.glEnd();

        gl.glPopMatrix();
    }

    @Override
    public void display(GLAutoDrawable drawable) {

        GL2 gl = drawable.getGL().getGL2();
        gl.glClear(GL2.GL_COLOR_BUFFER_BIT | GL2.GL_DEPTH_BUFFER_BIT);

        gl.glMatrixMode(GL2.GL_PROJECTION);
        gl.glLoadIdentity();
        
        
         //🌅 SOMBRA NARANJA (Luz ambiental global)
        float[] globalAmbient = {0.25f, 0.12f, 0.02f, 1.0f};
        gl.glLightModelfv(GL2.GL_LIGHT_MODEL_AMBIENT, globalAmbient, 0);
        
        

        glu.gluPerspective(45, (float)canvasWidth / canvasHeight, 0.1f, 100f);

        gl.glMatrixMode(GL2.GL_MODELVIEW);
        gl.glLoadIdentity();
        glu.gluLookAt(0,0,9, 0,-0.5,0, 0,1,0);

       
        // 🔥 Aqui podemos cambiar el color de la luz (fuego) cambiando los valores dentro de las variables fuegoR-G-B
        /* 
        Color verde 
        float fuegoR = Math.min(1.0f, 0.05f * intensidadFuego);
        float fuegoG = Math.max(0.0f, 1.0f - 0.05f * intensidadFuego);
        float fuegoB = Math.max(0.0f, 0.05f - 0.02f * intensidadFuego);
        */
        
        /*
        Color morado
        float fuegoR = Math.min(1.0f, 0.9f * intensidadFuego);
        float fuegoG = Math.max(0.0f, 0.05f - 0.02f * intensidadFuego);
        float fuegoB = Math.max(0.0f, 0.9f - 0.05f * intensidadFuego);
        */
        
        float fuegoR = Math.min(1.0f, 0.9f * intensidadFuego);          // rojo fuerte
        float fuegoG = Math.max(0.0f, 0.45f - 0.1f * intensidadFuego);  // verde se reduce al subir fuego
        float fuegoB = Math.max(0.0f, 0.25f - 0.12f * intensidadFuego); // azul casi desaparece con fuego fuerte

        float[] fireColor = {fuegoR, fuegoG, fuegoB, 1f};

        
        float[] lightPos   = {lightX, lightY, lightZ, 1f};

        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, lightPos, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_DIFFUSE, fireColor, 0);
        
        
        // 🔥 AMBIENTE NARANJA PARA LAS SOMBRAS
        //float[] ambientFire = {0.35f, 0.15f, 0.04f, 1f};
        //gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_AMBIENT, ambientFire, 0);

        
        
        gl.glLightf(GL2.GL_LIGHT0, GL2.GL_LINEAR_ATTENUATION, 0.015f / intensidadFuego);

        // 🔥 esfera de luz (solo decoración)
        gl.glPushMatrix();
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glTranslatef(lightX, lightY, lightZ);
        gl.glColor3f(fuegoR, fuegoG, fuegoB);
        glu.gluSphere(glu.gluNewQuadric(), 0.13, 8, 8);
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glPopMatrix();

        drawEscenario(gl);

        // ======================================
        // BASE REALISTA DEL TROMPO (AGREGADA)
        // ======================================
        gl.glPushMatrix();
        gl.glDisable(GL2.GL_TEXTURE_2D);

        // 1. Charola rectangular
        gl.glColor3f(0.55f, 0.55f, 0.58f);
        gl.glPushMatrix();
        gl.glTranslatef(0, -3.15f, 0);
        gl.glScalef(3.6f, 0.15f, 2.2f);
        gl.glBegin(GL2.GL_QUADS);

        gl.glVertex3f(-1, 1, -1);
        gl.glVertex3f( 1, 1, -1);
        gl.glVertex3f( 1, 1,  1);
        gl.glVertex3f(-1, 1,  1);

        gl.glVertex3f(-1, -1, 1);
        gl.glVertex3f( 1, -1, 1);
        gl.glVertex3f( 1,  1, 1);
        gl.glVertex3f(-1,  1, 1);

        gl.glVertex3f(-1, -1, -1);
        gl.glVertex3f( 1, -1, -1);
        gl.glVertex3f( 1,  1, -1);
        gl.glVertex3f(-1,  1, -1);

        gl.glVertex3f(-1, -1, -1);
        gl.glVertex3f(-1, -1,  1);
        gl.glVertex3f(-1,  1,  1);
        gl.glVertex3f(-1,  1, -1);

        gl.glVertex3f(1, -1, -1);
        gl.glVertex3f(1, -1,  1);
        gl.glVertex3f(1,  1,  1);
        gl.glVertex3f(1,  1, -1);

        gl.glEnd();
        gl.glPopMatrix();

        // 2. Disco metálico superior
        gl.glPushMatrix();
        gl.glTranslatef(0, -2.95f, 0);
        gl.glRotatef(-90, 1, 0, 0);

        GLUquadric disco = glu.gluNewQuadric();
        gl.glColor3f(0.7f, 0.7f, 0.75f);
        glu.gluDisk(disco, 0, 1.4, 30, 1);

        gl.glPopMatrix();

        // 3. Poste más grueso
        gl.glPushMatrix();
        gl.glTranslatef(0, -3.0f, 0);
        gl.glRotatef(-90, 1, 0, 0);

        GLUquadric tubo = glu.gluNewQuadric();
        gl.glColor3f(0.65f, 0.65f, 0.7f);
        glu.gluCylinder(tubo, 0.22, 0.22, 0.8, 16, 1);

        gl.glPopMatrix();

        gl.glEnable(GL2.GL_LIGHTING);
        gl.glPopMatrix();
        // ======================================
        // FIN DE LA BASE
        // ======================================

        gl.glPushMatrix();
        gl.glRotatef(rotationControlada, 0, 1, 0);

        gl.glPushMatrix();
        gl.glDisable(GL2.GL_TEXTURE_2D);
        gl.glColor3f(0.6f, 0.6f, 0.7f);
        gl.glTranslatef(0, -3.0f, 0);
        gl.glRotatef(-90, 1, 0, 0);
        GLUquadric quadPincho = glu.gluNewQuadric();
        glu.gluCylinder(quadPincho, 0.06, 0.06, 6.5, 12, 1);
        gl.glPopMatrix();

        gl.glPushMatrix();
        gl.glTranslatef(0, -2.0f, 0);

        if (texturaCarne != null) {
            gl.glEnable(GL2.GL_TEXTURE_2D);
            texturaCarne.bind(gl);

            if (intensidadFuego > intensidadMax * 0.75f) {
                gl.glColor3f(0.45f, 0.15f, 0.05f);
            } else {
                gl.glColor3f(1f, 1f, 1f);
            }
        }

        drawMejoradoTrompo(gl);
        gl.glDisable(GL2.GL_TEXTURE_2D);
        gl.glPopMatrix();

        gl.glPushMatrix();
        gl.glTranslatef(0, 2.1f, 0);
        if (texturaPina != null) {
            gl.glEnable(GL2.GL_TEXTURE_2D);
            texturaPina.bind(gl);
        }
        GLUquadric quadPina = glu.gluNewQuadric();
        glu.gluQuadricTexture(quadPina, true);
        gl.glRotatef(-90, 1, 0, 0);
        glu.gluCylinder(quadPina, 0.7, 0.6, 0.7, 20, 2);
        gl.glTranslatef(0, 0, 0.7f);
        glu.gluDisk(quadPina, 0, 0.6, 20, 1);
        gl.glDisable(GL2.GL_TEXTURE_2D);
        gl.glPopMatrix();

        gl.glPopMatrix();
    }

    // ============================================================
    // 🔥 CORRECCIÓN DEL UV MAPPING PARA QUE LA TEXTURA NO SE ESTIRE
    // ============================================================
    private void drawMejoradoTrompo(GL2 gl) {

        int stacks = 50;
        int slices = 40;
        float alturaTotal = 4.2f;

        float scaleU = 1.0f;
        float scaleY = 1.0f;

        for (int s = 0; s < stacks; s++) {

            float t0 = (float)s / stacks;
            float t1 = (float)(s + 1) / stacks;

            float y0 = t0 * alturaTotal;
            float y1 = t1 * alturaTotal;

            float r0 = carneNivel * (0.3f + 1.1f * (float)Math.sin(t0 * Math.PI / 1.8));
            float r1 = carneNivel * (0.3f + 1.1f * (float)Math.sin(t1 * Math.PI / 1.8));

            gl.glBegin(GL2.GL_QUAD_STRIP);

            for (int i = 0; i <= slices; i++) {

                float u = (float)i / slices;

                double ang = 2 * Math.PI * u;
                float cos = (float)Math.cos(ang);
                float sin = (float)Math.sin(ang);

                gl.glNormal3f(cos, 0, sin);

                gl.glTexCoord2f(u * scaleU, t0 * scaleY);
                gl.glVertex3f(cos * r0, y0, sin * r0);

                gl.glTexCoord2f(u * scaleU, t1 * scaleY);
                gl.glVertex3f(cos * r1, y1, sin * r1);
            }

            gl.glEnd();
        }
    }

    @Override
    public void reshape(GLAutoDrawable drawable, int x, int y, int w, int h) {
        canvasWidth = Math.max(w, 1);
        canvasHeight = Math.max(h, 1);
        drawable.getGL().getGL2().glViewport(0, 0, w, h);
    }

    @Override public void dispose(GLAutoDrawable drawable) {}

    @Override public void mouseDragged(MouseEvent e) { mouseMoved(e); }

    @Override
    public void mouseMoved(MouseEvent e) {
        lightX = ((float)e.getX() / canvasWidth - 0.5f) * 12f;
        lightY = -((float)e.getY() / canvasHeight - 0.5f) * 10f;
    }

    @Override
    public void keyPressed(KeyEvent e) {

        float giro = 4f;

        if (e.getKeyCode() == KeyEvent.VK_A) rotationControlada -= giro;
        if (e.getKeyCode() == KeyEvent.VK_D) rotationControlada += giro;

        if (e.getKeyCode() == KeyEvent.VK_R) {
            carneNivel -= pasoDesgaste;
            if (carneNivel < 0.12f) carneNivel = 0.12f;
        }

        if (e.getKeyCode() == KeyEvent.VK_F) {
            intensidadFuego += 0.2f;
            if (intensidadFuego > intensidadMax) intensidadFuego = intensidadMax;
        }

        if (e.getKeyCode() == KeyEvent.VK_G) {
            intensidadFuego -= 0.2f;
            if (intensidadFuego < intensidadMin) intensidadFuego = intensidadMin;
        }

        if (e.getKeyCode() == KeyEvent.VK_T) {
            rotationControlada = 0f;
            carneNivel = 1.0f;
            intensidadFuego = 1.0f;
            lightX = 2f;
            lightY = 0f;
            lightZ = 3f;
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
}




