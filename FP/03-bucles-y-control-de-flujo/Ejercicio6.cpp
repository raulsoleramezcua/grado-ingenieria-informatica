#include <iostream>
using namespace std;

int main()
{
    int x,y, mult = 1 ;
    cout << "Introduce el numero: ";
    cin >> x;
    cout << "Introduce el exponente: ";
    cin >> y;

    for(int i = 1; i <=y; ++i)
        {
            mult = mult*x;
        }
    cout << x << "^" << y << " = " << mult << endl;
    return 0;
}

