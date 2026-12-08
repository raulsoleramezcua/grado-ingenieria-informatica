#include <stdio.h>
#include "imatriz2d.h"
#include "ivector.h"
//Ejercicio 1 relacion
/*
 * Lo que trato de hacer con esta heurística es tendré otro vector de struct con sus campos a cero,quiero isertar en el campo pedido
 * el numero de pedido de menor a mayor ordenado y en el campo cobro el dinero que ganaria,lo que trato de hacer es recorrer el vector
 * buscando si en ese turno tengo entregas,si la tengo,comparo el cobro con el cobro del vector inicializado a 0 de tal forma que
 * si es mayor se inserta,si hay otra entrega en el mismo turno con mas cobro,se sustituira,y se hará esa entrega,si al final del bucle
 * no se encuentra entrega en ese turno,se buscara la entrega con mayor cobro y se realizará esa.
 */
void ejercicio1(ivector v,int t1,ivector w,int t2){
    int s=1;
    for(int i=0;i<t1-2;i++){
        for(int j=0;j<t1;j++){
            if(v[j].tiempolimit==s){
                if(w[s-1].cobro<v[j].cobro){
                    w[s-1]=v[j];
                }
            }
        }
        if(w[s].pedido==0){
            int mayorcobro=v[s-1].cobro;
            int mayor=v[s-1].pedido;
            for(int j=0;i<t1;i++){
                if(v[j].cobro>mayorcobro){
                    mayorcobro=v[j].cobro;
                    mayor=v[j].pedido;
                }
            }
            w[s-1].cobro=mayorcobro;
            w[s-1].pedido=mayor;
        }
    }
}

int main() {

    return 0;
}
