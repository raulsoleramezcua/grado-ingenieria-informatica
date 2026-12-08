.data
v: .word 7,4,23,12,6,20,17,8,3,10,11,23
.text
lui t0,%hi(v)
li a1,2
li a0,0
addi t0,t0 %lo(v)
li a5,0 #registro para ver si resto es 0
li a2,12 #numero de elementos
li a7,1
bucle:
    lw a3,0,t0    #dato
    lw a6,4,t0    #dato
    addi t0,t0,8
    rem a4,a3,a1
    addi a2,a2,-2
    rem a7,a6,a1
    beq a4,a5,bucle
    add a0,a3,a0
    addi a2,a2,-1

    beq a7,a5,bucle
    add a0,a6,a0
    
    blt zero,a2,bucle
    
    ecall

    
    
    
    



    



