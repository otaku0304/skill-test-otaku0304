import { manualDeposit, paymentHandler } from "@/Redux/Wallet/Action";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Skeleton } from "@/components/ui/skeleton";
import { DotFilledIcon } from "@radix-ui/react-icons";
import { useState } from "react";
import { useDispatch, useSelector } from "react-redux";

const TopupForm = () => {
  const [amount, setAmount] = useState("");
  const [description, setDescription] = useState("");
  const [paymentMethod, setPaymentMethod] = useState("RAZORPAY");
  const { wallet } = useSelector((store) => store);
  const dispatch = useDispatch();

  const handleAmountChange = (e) => {
    setAmount(e.target.value);
  };

  const handleDescriptionChange = (e) => {
    setDescription(e.target.value);
  };

  const handleSubmit = () => {
    if (!amount || amount <= 0) {
      alert("Please enter a valid amount");
      return;
    }
    
    if (paymentMethod === "MANUAL") {
      dispatch(
        manualDeposit({
          jwt: localStorage.getItem("jwt"),
          amount,
          description
        })
      );
    } else {
      dispatch(
        paymentHandler({
          jwt: localStorage.getItem("jwt"),
          paymentMethod,
          amount,
        })
      );
    }
  };

  return (
    <div className="pt-10 space-y-5">
      <div>
        <h1 className="pb-1">Enter Amount</h1>
        <Input
          onChange={handleAmountChange}
          value={amount}
          type="number"
          className="py-7 text-lg"
          placeholder="$9999"
        />
      </div>

      <div>
        <h1 className="pb-1">Description (Optional)</h1>
        <Input
          onChange={handleDescriptionChange}
          value={description}
          className="py-7 text-lg"
          placeholder="e.g. Savings deposit"
        />
      </div>

      <div>
        <h1 className="pb-1">Select payment method</h1>
        <RadioGroup
          onValueChange={(value) => {
            setPaymentMethod(value);
          }}
          className="flex flex-wrap gap-4"
          defaultValue="RAZORPAY"
        >
          <div className="flex items-center space-x-2 border p-3 px-5 rounded-md">
            <RadioGroupItem
              icon={DotFilledIcon}
              iconClassName="h-8 w-8"
              className="h-9 w-9"
              value="RAZORPAY"
              id="r1"
            />
            <Label htmlFor="r1">
              <div className="bg-white rounded-md px-5 py-2 w-32">
                <img
                  src="https://upload.wikimedia.org/wikipedia/commons/thumb/8/89/Razorpay_logo.svg/1200px-Razorpay_logo.svg.png"
                  alt=""
                />
              </div>
            </Label>
          </div>
          <div className="flex items-center space-x-2 rounded-md border p-3 px-5">
            <RadioGroupItem
              icon={DotFilledIcon}
              className="h-9 w-9"
              iconClassName="h-8 w-8"
              value="STRIPE"
              id="r2"
            />
            <Label htmlFor="r2">
              <div className="bg-white rounded-md px-5 py- w-32">
                <img
                  className="h-10"
                  src="https://upload.wikimedia.org/wikipedia/commons/thumb/b/ba/Stripe_Logo%2C_revised_2016.svg/768px-Stripe_Logo%2C_revised_2016.svg.png"
                  alt=""
                />
              </div>
            </Label>
          </div>
          <div className="flex items-center space-x-2 rounded-md border p-3 px-5">
            <RadioGroupItem
              icon={DotFilledIcon}
              className="h-9 w-9"
              iconClassName="h-8 w-8"
              value="MANUAL"
              id="r3"
            />
            <Label htmlFor="r3">
              <div className="bg-white rounded-md px-5 py-2 w-32 text-black font-semibold text-center">
                DIRECT LOAD
              </div>
            </Label>
          </div>
        </RadioGroup>
      </div>
      {wallet.loading ? (
        <Skeleton className="py-7 w-full" />
      ) : (
        <Button
          onClick={handleSubmit}
          className="w-full py-7 text-xl"
        >
          Submit
        </Button>
      )}
    </div>
  );
};

export default TopupForm;
