#include<iostream>
using namespace std;
 int main()
 {
     int num;
     cout<<"Introduce un numero: ";
     cin>>num;
     if(num>=18&&num<=25){
        cout<<num<<" esta en el rango";
     }else{
        cout<<"No esta en el rango";
     }
     return 0;
 }
