#include <iostream>

using namespace std;

int main(){

   char caracter;

   cout<<"Introduce vocal: ";
   cin>>caracter;


   if(caracter == 'a' || 'e' || 'i' || 'o' || 'u'){
       cout<<"es una vocal minuscula";
   }else
        if(caracter == 'A'||'E'||'I'||'O'||'U')
    {
       cout<<"es una vocal MAYUSCULA";
    }
   else{
    cout<<"No es una vocal";
   }

   return 0;
}

