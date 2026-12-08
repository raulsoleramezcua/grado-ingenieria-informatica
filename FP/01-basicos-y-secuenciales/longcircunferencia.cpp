#include <iostream>

using namespace std;
/**
Programa circunferencia
Entradas:longitud del radio
Salidas:tamaño de la circunferencia
*/
int main()
{
  const double PI = 3.1416; //Declaración cte
  float radio,longitud;//Declaración de variables
  cout <<"Introduce el valor del radio";
  cin >> radio; //Valor del teclado para la variable
  longitud = 2*PI*radio;
  cout << longitud;//Dato que devuelve
  cout << "la longitud de la circunferencia es" << longitud;
  // cin teclado hacia pantalla,cout pantalla hacia teclado
}
