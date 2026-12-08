#include<iostream>
using namespace std;
int main()
{
     const int TMAX=50;
    int t,n;
    float v[TMAX];
    do{
    cout<<"Introduce tamaño del vector(Entre 0 y "<<TMAX<<endl;
    cin>>t;
    }while(t<=0||t>TMAX);
    for(int i=0;i<t;i++)
    {
        cout<<"Introduce un elemento: ";
        cin>>v[i];
    }
    cout<<"Introduzca un numero"<<endl;
    cin>>n;
    bool esta = false;
    for (int i = 0; i < t; i++){
          if(n==v[i])
            esta = true;
    }
    if (esta == true)
    {
        cout<<n<<" se encuentra en el vector"<<endl;
    }else{
         cout<<n<<" no se encuentra en el vector"<<endl;
        }
    return 0;
}
