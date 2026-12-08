#include <cstdlib>
#include <iostream>
#include "Temazo.h"
#include "Garito.h"
#include "djutils.h"
#include "Fecha.h"

void mostrarTemazosAnteriores( Temazo v[], int tam, const Fecha &f){

    for (int i=0; i<tam; i++){
        if (v[i].getfechaUltimoUso()<f)
            muestraTemazoPantalla(v[i]);
    }

}
int main(int argc, char** argv) {


    Temazo vTemazos[20];

    Garito *pMiCasa = nullptr;
    pMiCasa = new Garito("Casa del DJ", "Direccion de la casa del DJ");

    Garito *vGaritos[10];
    for(int i = 0; i < 10; i++) {
        vGaritos[i] = nullptr;
    }

    vGaritos[0] = new Garito("Garito0", "Direccion del garito 0");
    vGaritos[1] = new Garito("Garito1", "Direccion del garito 1");

    vTemazos[0].setTitulo("Titulo1");
    vTemazos[0].setInterprete("Interprete1");
    vTemazos[0].setDuracion(137);
    vTemazos[0].setfechaUltimoUso(Fecha(5, 5, 2003));
    vTemazos[0].setnombreUltimoGarito(pMiCasa->getNombre());

    vTemazos[1].setTitulo("Titulo2");
    vTemazos[1].setInterprete("Interprete2");
    vTemazos[1].setDuracion(200);
    vTemazos[1].setfechaUltimoUso(Fecha(28, 5, 2022));
    vTemazos[1].setnombreUltimoGarito(vGaritos[0]->getNombre());

    vTemazos[2].setTitulo("Titulo3");
    vTemazos[2].setInterprete("Interprete3");
    vTemazos[2].setDuracion(250);
    vTemazos[2].setfechaUltimoUso(Fecha(6, 6, 2015));
    vTemazos[2].setnombreUltimoGarito(vGaritos[1]->getNombre());

    Fecha f(1, 1, 2015);
    mostrarTemazosAnteriores(vTemazos, 20, f);

    if (pMiCasa){
        delete pMiCasa;
        pMiCasa=nullptr;
    }
    if(vGaritos[0]){
        delete vGaritos[0];
        vGaritos[0]=nullptr;
    }
    if(vGaritos[1]){
        delete vGaritos[1];
        vGaritos[1]=nullptr;
    }
    return 0;
}

