.data
array: .word 7,4,23,12,6,20,17,8,3,10
.text

li a7,1
li a0,0
la t0,array
li a1,10
li a3,10
bucle:
    lw a2,0(t0)
    addi a1,a1,-1
    addi t0,t0,4
    add a0,a0,a2
    blt zero,a1,bucle
    j fin

fin:
    div a0,a0,a3
    ecall