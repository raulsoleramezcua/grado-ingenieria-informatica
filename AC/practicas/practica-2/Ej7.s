.data
array: .word 7,4,23,12,6,20,17,8,3,10
.text

li a7,1
li a0,0
li a3,2
li a1,10
la t0,array
bucle:
    lw a2,0(t0)
    rem a4,a2,a3
    beq a4,zero par
    impar:
        add a0,a0,a2
    par:
        addi a1,a1,-1
        addi t0,t0,4
        blt zero,a1,bucle
        j fin

fin:
    ecall