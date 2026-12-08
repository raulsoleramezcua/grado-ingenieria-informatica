/*************************ivector.h***************************/
/*         Módulo de cabeceras para uso de objetos           */
/*                   VECTORES DE ENTEROS                     */
/*************************************************************/

#ifndef IVECTOR

#define IVECTOR
struct pedidos{
    int pedido;
    int tiempolimit;
    int cobro;
};

typedef struct pedidos*ivector;

ivector icreavector(int tam);
void ifreevector(ivector *v);

#endif
